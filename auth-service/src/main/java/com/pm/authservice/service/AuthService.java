package com.pm.authservice.service;

import com.pm.authservice.domain.AuthenticationResult;
import com.pm.authservice.domain.FailureReason;
import com.pm.authservice.infrastructure.webhook.AuthEventWebhookService;
import com.pm.authservice.exception.InvalidCredentialsException;
import com.pm.authservice.exception.UserAlreadyExistsException;
import com.pm.authservice.exception.EmailNotVerifiedException;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.AuthUser;
import com.pm.authservice.model.PasswordHistory;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.repository.AuthUserRepository;
import com.pm.authservice.repository.PasswordHistoryRepository;
import com.pm.authservice.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pm.authservice.config.AuthProperties;
import com.pm.authservice.config.ServicesProperties;
import io.micrometer.observation.annotation.Observed;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Observed(name = "auth.service")
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AppUserRepository userRepo;
    private final AuthUserRepository authUserRepo;
    private final PasswordHistoryRepository passwordHistoryRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailVerificationService emailVerificationService;
    private final PasswordValidationService passwordValidationService;
    private final AccountSecurityService accountSecurityService;
    private final SessionManagementService sessionManagementService;
    private final AuthEventWebhookService authEventWebhookService;

    private final AuthProperties authProperties;
    private final ServicesProperties servicesProperties;

    public AuthService(AppUserRepository userRepo,
            AuthUserRepository authUserRepo,
            PasswordHistoryRepository passwordHistoryRepo,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            EmailVerificationService emailVerificationService,
            PasswordValidationService passwordValidationService,
            AccountSecurityService accountSecurityService,
            SessionManagementService sessionManagementService,
            AuthEventWebhookService authEventWebhookService,
            AuthProperties authProperties,
            ServicesProperties servicesProperties) {
        this.userRepo = userRepo;
        this.authUserRepo = authUserRepo;
        this.passwordHistoryRepo = passwordHistoryRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailVerificationService = emailVerificationService;
        this.passwordValidationService = passwordValidationService;
        this.accountSecurityService = accountSecurityService;
        this.sessionManagementService = sessionManagementService;
        this.authEventWebhookService = authEventWebhookService;
        this.authProperties = authProperties;
        this.servicesProperties = servicesProperties;
    }

    @Transactional
    public AppUser register(String username, String rawPassword, String email) {
        String normEmail = (email == null || email.isBlank()) ? null : email.trim().toLowerCase();

        // Check if user already exists
        if (normEmail != null) {
            userRepo.findByEmail(normEmail).ifPresent(u -> {
                throw new UserAlreadyExistsException("user already exists");
            });
        }

        // Validate password if provided
        if (rawPassword != null && !rawPassword.isBlank()) {
            PasswordValidationService.PasswordValidationResult validationResult = passwordValidationService
                    .validate(rawPassword);
            if (!validationResult.isValid()) {
                throw new IllegalArgumentException("Password validation failed: " + validationResult.getErrorMessage());
            }
        }

        String uname = (username == null || username.isBlank()) ? deriveUsernameFromEmail(normEmail) : username.trim();
        if (userRepo.findByUsername(uname).isPresent()) {
            uname = uniquifyUsername(uname);
        }

        AuthUser au = authUserRepo.save(new AuthUser());
        AppUser u = new AppUser();
        u.setAuthUser(au);
        u.setUsername(uname);

        if (rawPassword != null && !rawPassword.isBlank()) {
            String encodedPassword = passwordEncoder.encode(rawPassword);
            u.setPasswordHash(encodedPassword);
            u.setLastPasswordChange(Instant.now());
            u.setPasswordExpiryDate(Instant.now().plus(authProperties.account().passwordExpiryDays(), ChronoUnit.DAYS));

            // Save to password history
            savePasswordHistory(au.getId(), encodedPassword);
        }

        u.setEmail(normEmail);
        u.setEnabled(true);
        u = userRepo.save(u);

        if (normEmail != null) {
            emailVerificationService.createAndSend(au, normEmail);
        }

        // ⭐ Sync user to User Service
        if (servicesProperties.userService().syncEnabled()) {
            // Derive a proper display name from username (e.g., "john_doe" -> "John Doe")
            String displayName = deriveDisplayName(uname);
            syncUserToUserService(au.getId(), uname, normEmail, displayName);
        }

        log.info("User registered successfully: {}", uname);
        return u;
    }

    @Transactional
    public AuthenticationResult loginWithResult(String username, String password) {
        return loginWithResult(username, password, null, null);
    }

    @Transactional
    public String login(String username, String password) {
        return login(username, password, null, null);
    }

    /**
     * Modern login method returning sealed AuthenticationResult.
     * Replaces exception-based control flow with type-safe result handling.
     */
    @Transactional
    public AuthenticationResult loginWithResult(String username, String password, String ipAddress, String userAgent) {
        // Check if account is locked
        if (accountSecurityService.isAccountLocked(username)) {
            long remainingSeconds = accountSecurityService.getLockoutRemainingSeconds(username);
            accountSecurityService.recordLoginAttempt(username, ipAddress, userAgent, false, "ACCOUNT_LOCKED");
            return new AuthenticationResult.AccountLocked(remainingSeconds);
        }

        AppUser user = userRepo.findByUsername(username).orElse(null);
        if (user == null) {
            accountSecurityService.recordLoginAttempt(username, ipAddress, userAgent, false, "USER_NOT_FOUND");
            return new AuthenticationResult.Failure(FailureReason.USER_NOT_FOUND, "Invalid credentials");
        }

        // Check if user is enabled
        if (!user.isEnabled()) {
            accountSecurityService.recordLoginAttempt(username, ipAddress, userAgent, false, "ACCOUNT_DISABLED");
            return new AuthenticationResult.Failure(FailureReason.ACCOUNT_DISABLED, "Account is disabled");
        }

        // Validate password
        if (password == null || password.isBlank()) {
            accountSecurityService.recordLoginAttempt(username, ipAddress, userAgent, false, "EMPTY_PASSWORD");
            return new AuthenticationResult.Failure(FailureReason.EMPTY_PASSWORD, "Invalid credentials");
        }

        if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            accountSecurityService.recordLoginAttempt(username, ipAddress, userAgent, false, "INVALID_PASSWORD");
            return new AuthenticationResult.Failure(FailureReason.INVALID_PASSWORD, "Invalid credentials");
        }

        // Check email verification if enforced
        if (authProperties.emailVerification().enforceLogin() && user.getEmail() != null && !user.getEmail().isBlank()
                && !user.isEmailVerified()) {
            accountSecurityService.recordLoginAttempt(username, ipAddress, userAgent, false, "EMAIL_NOT_VERIFIED");
            return new AuthenticationResult.EmailNotVerified(user.getEmail());
        }

        // Check password expiry
        if (user.getPasswordExpiryDate() != null && Instant.now().isAfter(user.getPasswordExpiryDate())) {
            accountSecurityService.recordLoginAttempt(username, ipAddress, userAgent, false, "PASSWORD_EXPIRED");
            return new AuthenticationResult.PasswordExpired(username);
        }

        // Generate JWT token (UNCHANGED - preserves security logic)
        Long authUserId = user.getAuthUser() != null ? user.getAuthUser().getId() : null;
        String token = jwtUtil.generateToken(user.getUsername(), authUserId);

        // Create session (UNCHANGED)
        if (authUserId != null) {
            sessionManagementService.createSession(authUserId, token, ipAddress, userAgent);
        }

        // Record successful login
        accountSecurityService.recordLoginAttempt(username, ipAddress, userAgent, true, null);

        log.info("User logged in successfully: {}", username);
        return new AuthenticationResult.Success(token, authUserId, user.getUsername());
    }

    /**
     * Legacy login method for backward compatibility.
     * Delegates to loginWithResult and throws exceptions for failures.
     */
    @Transactional
    public String login(String username, String password, String ipAddress, String userAgent) {
        AuthenticationResult result = loginWithResult(username, password, ipAddress, userAgent);

        return switch (result) {
            case AuthenticationResult.Success(var token, var _, var _) -> token;
            case AuthenticationResult.AccountLocked(var remainingSeconds) ->
                throw new InvalidCredentialsException(
                        "Account is locked due to too many failed login attempts. Try again in " +
                                (remainingSeconds / 60) + " minutes.");
            case AuthenticationResult.EmailNotVerified(var _) ->
                throw new EmailNotVerifiedException("email_not_verified");
            case AuthenticationResult.PasswordExpired(var _) ->
                throw new InvalidCredentialsException("Password has expired. Please reset your password.");
            case AuthenticationResult.Failure(var _, var message) ->
                throw new InvalidCredentialsException(message);
        };
    }

    /**
     * Changes user password with validation and history check
     */
    @Transactional
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        AppUser user = userRepo.findByUsername(username)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        // Verify old password
        if (user.getPasswordHash() == null || !passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        // Validate new password
        PasswordValidationService.PasswordValidationResult validationResult = passwordValidationService
                .validate(newPassword);
        if (!validationResult.isValid()) {
            throw new IllegalArgumentException("Password validation failed: " + validationResult.getErrorMessage());
        }

        // Check password history
        List<PasswordHistory> recentPasswords = passwordHistoryRepo.findRecentPasswordsByUserId(
                user.getId(), authProperties.password().historyCount());

        for (PasswordHistory history : recentPasswords) {
            if (passwordEncoder.matches(newPassword, history.getPasswordHash())) {
                throw new IllegalArgumentException(
                        "Password has been used recently. Please choose a different password.");
            }
        }

        // Update password
        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPasswordHash(encodedPassword);
        user.setLastPasswordChange(Instant.now());
        user.setPasswordExpiryDate(Instant.now().plus(authProperties.account().passwordExpiryDays(), ChronoUnit.DAYS));
        userRepo.save(user);

        // Save to password history
        savePasswordHistory(user.getId(), encodedPassword);

        // Revoke all existing sessions
        Long authUserId = user.getAuthUser() != null ? user.getAuthUser().getId() : null;
        if (authUserId != null) {
            sessionManagementService.revokeAllSessions(authUserId, "PASSWORD_CHANGED");
        }

        log.info("Password changed for user: {}", username);
        return true;
    }

    /**
     * Saves password to history
     */
    private void savePasswordHistory(Long userId, String passwordHash) {
        PasswordHistory history = new PasswordHistory();
        history.setUserId(userId);
        history.setPasswordHash(passwordHash);
        passwordHistoryRepo.save(history);
    }

    private String deriveUsernameFromEmail(String email) {
        if (email == null) {
            return uniquifyUsername("user");
        }
        String base = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
        base = base.replaceAll("[^a-zA-Z0-9._-]", "");
        if (base.isBlank())
            base = "user";
        return base;
    }

    private String uniquifyUsername(String base) {
        String b = (base == null || base.isBlank()) ? "user" : base;
        String candidate = b;
        int i = 1;
        while (userRepo.findByUsername(candidate).isPresent()) {
            candidate = b + i;
            i++;
            if (i > 1000)
                break;
        }
        return candidate;
    }

    /**
     * Derive a user-friendly display name from username
     * Examples: john_doe -> John Doe, johnsmith -> Johnsmith
     */
    private String deriveDisplayName(String username) {
        if (username == null || username.isBlank()) {
            return "User";
        }

        // Replace underscores and dots with spaces
        String cleaned = username.replace("_", " ").replace(".", " ");

        // Split by spaces and capitalize first letter of each word
        String[] parts = cleaned.split("\\s+");
        StringBuilder displayName = new StringBuilder();

        for (String part : parts) {
            if (!part.isEmpty()) {
                displayName.append(Character.toUpperCase(part.charAt(0)));
                if (part.length() > 1) {
                    displayName.append(part.substring(1).toLowerCase());
                }
                displayName.append(" ");
            }
        }

        String result = displayName.toString().trim();
        return result.isEmpty() ? username : result;
    }

    /**
     * Synchronizes user creation to User Service via gRPC.
     * This ensures users exist in both Auth Service and User Service.
     *
     * @param authUserId The auth user ID (used as user ID in User Service)
     * @param username   The username
     * @param email      The email address
     * @param name       The display name
     */
    private void syncUserToUserService(Long authUserId, String username, String email, String name) {
        if (!servicesProperties.userService().syncEnabled()) {
            log.info("⚠️ User service sync is disabled - skipping sync for user: {}", username);
            return;
        }

        try {
            log.info("🔄 Syncing user to User Service via webhook: {} (ID: {})", username, authUserId);

            // Send USER_REGISTERED event via webhook
            authEventWebhookService.sendUserRegisteredEvent(
                    String.valueOf(authUserId),
                    username,
                    email,
                    name);

            log.info("✅ User registration webhook sent successfully for: {} (ID: {})",
                    username, authUserId);

        } catch (Exception e) {
            // Log error but don't fail registration
            log.error("❌ Unexpected error during user sync webhook for: {}. Error: {}",
                    username, e.getMessage());
            log.error("User created in Auth Service but sync failed. Manual sync may be required.");
        }
    }
}
