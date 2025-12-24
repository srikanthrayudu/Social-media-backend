package com.pm.authservice.service;

import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.AuthUser;
import com.pm.authservice.model.PasskeyCredential;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.repository.AuthUserRepository;
import com.pm.authservice.repository.PasskeyCredentialRepository;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Observed(name = "webauthn.service")
public class WebAuthnService {

    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, String> regChallenges = new ConcurrentHashMap<>();
    private final Map<String, String> authChallenges = new ConcurrentHashMap<>();

    private final AppUserRepository userRepo;
    private final AuthUserRepository authUserRepo;
    private final PasskeyCredentialRepository credRepo;
    private final EmailVerificationService emailVerificationService;

    public WebAuthnService(AppUserRepository userRepo, AuthUserRepository authUserRepo,
            PasskeyCredentialRepository credRepo, EmailVerificationService emailVerificationService) {
        this.userRepo = userRepo;
        this.authUserRepo = authUserRepo;
        this.credRepo = credRepo;
        this.emailVerificationService = emailVerificationService;
    }

    private String principalKey(String username, String email) {
        if (email != null && !email.isBlank())
            return email.trim().toLowerCase();
        if (username != null && !username.isBlank())
            return username.trim();
        return "";
    }

    public Map<String, Object> startRegistration(String username, String email) {
        // Try link by email first
        AppUser appUser = null;
        if (email != null && !email.isBlank()) {
            appUser = userRepo.findByEmail(email.trim()).orElse(null);
        }
        if (appUser == null && username != null && !username.isBlank()) {
            appUser = userRepo.findByUsername(username.trim()).orElse(null);
        }
        if (appUser == null) {
            AuthUser au = authUserRepo.save(new AuthUser());
            AppUser u = new AppUser();
            u.setAuthUser(au);
            u.setUsername((username != null && !username.isBlank()) ? username.trim() : email);
            u.setPasswordHash(null);
            u.setEmail(email);
            u.setEnabled(true);
            appUser = userRepo.save(u);
        } else if ((appUser.getEmail() == null || appUser.getEmail().isBlank()) && email != null && !email.isBlank()) {
            appUser.setEmail(email.trim());
            userRepo.save(appUser);
        }

        String key = principalKey(username, email);
        String challenge = generateChallenge();
        regChallenges.put(key, challenge);
        String uname = appUser.getUsername();
        return Map.of(
                "challenge", challenge,
                "rp", Map.of("name", "Auth Service", "id", "localhost"),
                "user",
                Map.of("id", base64Url(uname.getBytes()), "name", uname, "displayName",
                        (email != null ? email : uname)),
                "pubKeyCredParams", new Object[] { Map.of("type", "public-key", "alg", -7) },
                "timeout", 60000);
    }

    public boolean finishRegistration(String username, String email, Map<String, Object> attestationResponse) {
        String key = principalKey(username, email);
        String expected = regChallenges.remove(key);
        if (expected == null)
            return false;
        String rawId = (String) attestationResponse.get("rawId");
        if (rawId == null || rawId.isBlank())
            return false;
        AppUser user = null;
        if (email != null && !email.isBlank())
            user = userRepo.findByEmail(email.trim()).orElse(null);
        if (user == null && username != null && !username.isBlank())
            user = userRepo.findByUsername(username.trim()).orElse(null);
        if (user == null)
            return false;
        if (credRepo.findByCredentialIdBase64(rawId).isEmpty()) {
            PasskeyCredential cred = new PasskeyCredential();
            cred.setAuthUser(user.getAuthUser());
            cred.setCredentialIdBase64(rawId);
            cred.setSignCount(0);
            cred.setStatus("ACTIVE");
            cred.setCreatedAt(Instant.now());
            credRepo.save(cred);
        }
        // Send verification email if email present and not yet verified
        if (email != null && !email.isBlank() && !user.isEmailVerified() && user.getAuthUser() != null) {
            emailVerificationService.createAndSend(user.getAuthUser(), email.trim());
        }
        return true;
    }

    public Map<String, Object> startAuthentication(String username, String email) {
        String key = principalKey(username, email);
        String challenge = generateChallenge();
        authChallenges.put(key, challenge);
        Long authUserId = null;
        if (email != null && !email.isBlank()) {
            authUserId = userRepo.findByEmail(email.trim()).map(u -> u.getAuthUser().getId()).orElse(null);
        }
        if (authUserId == null && username != null && !username.isBlank()) {
            authUserId = userRepo.findByUsername(username.trim()).map(u -> u.getAuthUser().getId()).orElse(null);
        }
        List<Map<String, Object>> allow = authUserId == null ? List.of()
                : credRepo.findAllByAuthUserId(authUserId).stream()
                        .map(c -> Map.<String, Object>of("id", c.getCredentialIdBase64(), "type", "public-key"))
                        .toList();
        return Map.of(
                "challenge", challenge,
                "allowCredentials", allow.toArray(),
                "timeout", 60000);
    }

    public AuthUser finishAuthentication(String username, String email, Map<String, Object> assertionResponse) {
        String key = principalKey(username, email);
        String expected = authChallenges.remove(key);
        if (expected == null)
            return null;
        String rawId = (String) assertionResponse.get("rawId");
        if (rawId == null || rawId.isBlank())
            return null;
        return credRepo.findByCredentialIdBase64(rawId)
                .map(c -> {
                    c.setLastUsedAt(Instant.now());
                    credRepo.save(c);
                    return c.getAuthUser();
                })
                .orElse(null);
    }

    private String generateChallenge() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return base64Url(bytes);
    }

    private String base64Url(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }
}
