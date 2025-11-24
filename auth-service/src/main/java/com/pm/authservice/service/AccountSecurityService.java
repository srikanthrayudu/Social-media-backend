package com.pm.authservice.service;

import com.pm.authservice.infrastructure.webhook.AuthEventWebhookService;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.LoginAttempt;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.repository.LoginAttemptRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Handles account security including brute-force protection,
 * account lockout, and login attempt tracking
 */
@Service
public class AccountSecurityService {

    private static final Logger log = LoggerFactory.getLogger(AccountSecurityService.class);

    private final AppUserRepository userRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final AuthEventWebhookService webhookService;

    @Value("${auth.account.max-login-attempts:5}")
    private int maxLoginAttempts;

    @Value("${auth.account.lockout-duration-minutes:30}")
    private int lockoutDurationMinutes;

    @Value("${auth.audit.enabled:true}")
    private boolean auditEnabled;

    public AccountSecurityService(
            AppUserRepository userRepository,
            LoginAttemptRepository loginAttemptRepository,
            @Autowired(required = false) AuthEventWebhookService webhookService) {
        this.userRepository = userRepository;
        this.loginAttemptRepository = loginAttemptRepository;
        this.webhookService = webhookService;
    }

    /**
     * Records a login attempt for auditing and brute-force protection
     */
    @Transactional
    public void recordLoginAttempt(String username, String ipAddress, String userAgent,
                                   boolean successful, String failureReason) {
        if (!auditEnabled) {
            return;
        }

        LoginAttempt attempt = new LoginAttempt();
        attempt.setUsername(username);
        attempt.setIpAddress(ipAddress);
        attempt.setUserAgent(userAgent);
        attempt.setSuccessful(successful);
        attempt.setFailureReason(failureReason);
        attempt.setCreatedAt(Instant.now());

        loginAttemptRepository.save(attempt);

        if (successful) {
            // Reset failed attempts counter on successful login
            userRepository.findByUsername(username).ifPresent(user -> {
                user.setFailedLoginAttempts(0);
                user.setLastLoginAt(Instant.now());
                if (user.isAccountLocked()) {
                    user.setAccountLocked(false);
                    user.setLockedUntil(null);
                }
                userRepository.save(user);
            });
        } else {
            // Increment failed attempts and potentially lock account
            incrementFailedAttempts(username);
        }
    }

    /**
     * Checks if an account is locked
     */
    public boolean isAccountLocked(String username) {
        return userRepository.findByUsername(username)
                .map(user -> {
                    if (!user.isAccountLocked()) {
                        return false;
                    }

                    // Check if lockout has expired
                    if (user.getLockedUntil() != null && Instant.now().isAfter(user.getLockedUntil())) {
                        user.setAccountLocked(false);
                        user.setLockedUntil(null);
                        user.setFailedLoginAttempts(0);
                        userRepository.save(user);
                        return false;
                    }

                    return true;
                })
                .orElse(false);
    }

    /**
     * Gets the time remaining for account lockout
     */
    public Long getLockoutRemainingSeconds(String username) {
        return userRepository.findByUsername(username)
                .filter(AppUser::isAccountLocked)
                .map(user -> {
                    if (user.getLockedUntil() == null) {
                        return 0L;
                    }
                    long seconds = Instant.now().until(user.getLockedUntil(), ChronoUnit.SECONDS);
                    return Math.max(0, seconds);
                })
                .orElse(0L);
    }

    /**
     * Increments failed login attempts and locks account if threshold exceeded
     */
    @Transactional
    protected void incrementFailedAttempts(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);

            if (attempts >= maxLoginAttempts) {
                user.setAccountLocked(true);
                user.setLockedUntil(Instant.now().plus(lockoutDurationMinutes, ChronoUnit.MINUTES));
                log.warn("Account locked for user '{}' after {} failed attempts", username, attempts);

                // ✅ NEW: Notify other services of account lockout
                if (webhookService != null && user.getAuthUser() != null) {
                    String userId = user.getAuthUser().getId().toString();
                    String reason = "Too many failed login attempts (" + attempts + ")";
                    log.info("🔔 Sending account locked event for user: {}", userId);
                    webhookService.sendAccountLockedEvent(userId, reason);
                }
            }

            userRepository.save(user);
        });
    }

    /**
     * Manually unlocks an account (for admin use)
     */
    @Transactional
    public boolean unlockAccount(String username) {
        return userRepository.findByUsername(username)
                .map(user -> {
                    user.setAccountLocked(false);
                    user.setLockedUntil(null);
                    user.setFailedLoginAttempts(0);
                    userRepository.save(user);
                    log.info("Account manually unlocked for user '{}'", username);

                    // ✅ NEW: Notify other services of account unlock
                    if (webhookService != null && user.getAuthUser() != null) {
                        String userId = user.getAuthUser().getId().toString();
                        log.info("🔔 Sending account unlocked event for user: {}", userId);
                        // Using PASSWORD_CHANGED type as proxy for session invalidation
                        webhookService.sendPasswordChangedEvent(userId);
                    }

                    return true;
                })
                .orElse(false);
    }

    /**
     * Gets recent failed login attempts for a user
     */
    public long getRecentFailedAttempts(String username, int minutes) {
        Instant since = Instant.now().minus(minutes, ChronoUnit.MINUTES);
        return loginAttemptRepository.countFailedAttemptsSince(username, since);
    }

    /**
     * Cleanup old login attempts (should be run periodically)
     */
    @Transactional
    public void cleanupOldLoginAttempts(int retentionDays) {
        Instant cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS);
        loginAttemptRepository.deleteByCreatedAtBefore(cutoff);
    }
}

