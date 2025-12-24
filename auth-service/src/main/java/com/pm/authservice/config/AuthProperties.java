package com.pm.authservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for authentication and security settings.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "auth")
public record AuthProperties(
        JwtConfig jwt,
        EmailVerificationConfig emailVerification,
        PasswordConfig password,
        AccountConfig account,
        WebhookConfig webhook,
        AuditConfig audit,
        AppConfig app,
        SessionConfig session,
        DevConfig dev) {
    /**
     * JWT token configuration.
     */
    public record JwtConfig(String secret, int expirationHours) {
        public JwtConfig {
            if (secret == null || secret.isBlank()) {
                throw new IllegalArgumentException("JWT secret cannot be blank");
            }
        }
    }

    /**
     * Email verification settings.
     */
    public record EmailVerificationConfig(
            boolean enforceLogin,
            int tokenTtlHours) {
    }

    /**
     * Password policy configuration.
     */
    public record PasswordConfig(
            int minLength,
            int maxLength,
            boolean requireUppercase,
            boolean requireLowercase,
            boolean requireDigit,
            boolean requireSpecial,
            String specialChars,
            int historyCount) {
        public PasswordConfig {
            if (minLength < 1 || maxLength < minLength) {
                throw new IllegalArgumentException("Invalid password length configuration");
            }
        }
    }

    /**
     * Account security configuration.
     */
    public record AccountConfig(
            int maxLoginAttempts,
            int lockoutDurationMinutes,
            int passwordExpiryDays) {
        public AccountConfig {
            if (maxLoginAttempts < 1 || lockoutDurationMinutes < 1 || passwordExpiryDays < 1) {
                throw new IllegalArgumentException("Invalid account security configuration");
            }
        }
    }

    /**
     * Webhook configuration for event notifications.
     */
    public record WebhookConfig(
            String secret,
            String targetServices) {
    }

    /**
     * Audit configuration.
     */
    public record AuditConfig(
            boolean enabled,
            boolean logSuccessfulLogin,
            boolean logFailedLogin,
            int retentionDays) {
    }

    /**
     * App settings.
     */
    public record AppConfig(String baseUrl) {
    }

    /**
     * Session configuration.
     */
    public record SessionConfig(
            int maxConcurrentSessions) {
    }

    /**
     * Development configuration.
     */
    public record DevConfig(
            boolean enabled,
            String username,
            String email,
            String password) {
    }
}
