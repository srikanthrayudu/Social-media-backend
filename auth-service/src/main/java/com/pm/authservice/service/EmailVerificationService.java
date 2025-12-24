package com.pm.authservice.service;

import com.pm.authservice.model.AuthUser;
import com.pm.authservice.model.EmailVerificationToken;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.repository.EmailVerificationTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.pm.authservice.config.AuthProperties;
import io.micrometer.observation.annotation.Observed;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

@Service
@Observed(name = "email.verification.service")
public class EmailVerificationService {
    private static final Logger log = LoggerFactory.getLogger(EmailVerificationService.class);

    private final EmailVerificationTokenRepository tokenRepo;
    private final AppUserRepository userRepo;
    private final SecureRandom random = new SecureRandom();

    private final AuthProperties authProperties;

    public EmailVerificationService(EmailVerificationTokenRepository tokenRepo, AppUserRepository userRepo,
            AuthProperties authProperties) {
        this.tokenRepo = tokenRepo;
        this.userRepo = userRepo;
        this.authProperties = authProperties;
    }

    public void createAndSend(AuthUser authUser, String email) {
        if (authUser == null || email == null || email.isBlank())
            return;
        // optionally invalidate old tokens for this auth user
        tokenRepo.deleteByAuthUserId(authUser.getId());

        EmailVerificationToken evt = new EmailVerificationToken();
        evt.setAuthUser(authUser);
        evt.setToken(generateToken());
        evt.setExpiresAt(Instant.now().plus(Duration.ofHours(authProperties.emailVerification().tokenTtlHours())));
        evt = tokenRepo.save(evt);

        String base = authProperties.app().baseUrl() == null ? "" : authProperties.app().baseUrl();
        String link = base + "/v1/auth/verify-email?token=" + evt.getToken();
        log.info("Verification link for {}: {}", email, link);
    }

    public boolean verify(String token) {
        if (token == null || token.isBlank())
            return false;
        Optional<EmailVerificationToken> opt = tokenRepo.findByToken(token.trim());
        if (opt.isEmpty())
            return false;
        EmailVerificationToken evt = opt.get();
        if (evt.isUsed() || evt.isExpired())
            return false;
        // Mark user as verified
        AuthUser au = evt.getAuthUser();
        userRepo.findByAuthUserId(au.getId()).ifPresent(u -> {
            u.setEmailVerified(true);
            userRepo.save(u);
        });
        evt.setUsedAt(Instant.now());
        tokenRepo.save(evt);
        return true;
    }

    public void resendForEmail(String email) {
        if (email == null || email.isBlank())
            return;
        userRepo.findByEmail(email.trim()).ifPresent(user -> {
            if (!user.isEmailVerified() && user.getAuthUser() != null) {
                createAndSend(user.getAuthUser(), email.trim());
            } else {
                // already verified, nothing to do
                log.info("Resend requested for already-verified email: {}", email);
            }
        });
        // if not found, we do nothing to avoid leaking existence
    }

    @Scheduled(cron = "0 0 * * * *") // every hour
    public void cleanupExpired() {
        try {
            Long n = tokenRepo.deleteByExpiresAtBefore(Instant.now());
            if (n != null && n > 0) {
                log.info("Cleaned up {} expired email verification tokens", n);
            }
        } catch (Exception e) {
            log.error("Failed to cleanup expired tokens: {}", e.getMessage());
        }
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
