package com.pm.authservice.service;

import com.pm.authservice.infrastructure.webhook.AuthEventWebhookService;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.PasswordResetToken;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.repository.PasswordResetTokenRepository;
import jakarta.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import io.micrometer.observation.annotation.Observed;

@Service
@Observed(name = "password.reset.service")
public class PasswordResetService implements PasswordResetOperations {
    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final Duration TOKEN_TTL = Duration.ofMinutes(30);

    private final AppUserRepository userRepo;
    private final PasswordResetTokenRepository tokenRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthEventWebhookService webhookService;

    public PasswordResetService(
            AppUserRepository userRepo,
            PasswordResetTokenRepository tokenRepo,
            PasswordEncoder passwordEncoder,
            @Nullable AuthEventWebhookService webhookService) {
        this.userRepo = userRepo;
        this.tokenRepo = tokenRepo;
        this.passwordEncoder = passwordEncoder;
        this.webhookService = webhookService;
    }

    @Override
    public void requestReset(String email, String appBaseUrl) {
        if (email == null || email.isBlank())
            return;
        Optional<AppUser> userOpt = userRepo.findByEmail(email.trim());
        if (userOpt.isEmpty()) {
            // Do not reveal if user exists; log for local dev/demo
            log.info("Password reset requested for email: {} (no matching user)", email);
            return;
        }
        AppUser user = userOpt.get();

        PasswordResetToken prt = new PasswordResetToken();
        prt.setUser(user);
        prt.setToken(generateToken());
        prt.setExpiresAt(Instant.now().plus(TOKEN_TTL));
        prt = tokenRepo.save(prt);

        String base = appBaseUrl == null ? "" : appBaseUrl;
        String link = base + "/reset?token=" + prt.getToken();
        log.info("Password reset link for {}: {}", email, link);
    }

    @Override
    public boolean resetPassword(String token, String newPassword) {
        if (token == null || token.isBlank() || newPassword == null || newPassword.isBlank())
            return false;
        Optional<PasswordResetToken> opt = tokenRepo.findByToken(token.trim());
        if (opt.isEmpty())
            return false;
        PasswordResetToken prt = opt.get();
        if (prt.isUsed() || prt.isExpired())
            return false;

        AppUser user = prt.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepo.save(user);

        prt.setUsedAt(Instant.now());
        tokenRepo.save(prt);

        // ✅ NEW: Notify other services of password change
        if (webhookService != null && user.getAuthUser() != null) {
            log.info("🔔 Sending password changed event for user: {}", user.getAuthUser().getId());
            webhookService.sendPasswordChangedEvent(user.getAuthUser().getId().toString());
        }

        return true;
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
