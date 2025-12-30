package com.pm.mediaservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for auth integration in media service.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "auth")
public record MediaAuthProperties(
        JwtConfig jwt,
        WebhookConfig webhook
) {
    /**
     * JWT configuration for token validation.
     */
    public record JwtConfig(
            String secret,
            long expirationMs
    ) {
        public JwtConfig {
            if (secret == null || secret.isBlank()) {
                throw new IllegalArgumentException("JWT secret cannot be blank");
            }
            if (expirationMs <= 0) {
                expirationMs = 3600000L; // 1 hour default
            }
        }
    }

    /**
     * Auth webhook configuration.
     */
    public record WebhookConfig(
            String secret
    ) {
        public WebhookConfig {
            if (secret == null || secret.isBlank()) {
                secret = "default-webhook-secret-change-me-in-production";
            }
        }
    }
}

