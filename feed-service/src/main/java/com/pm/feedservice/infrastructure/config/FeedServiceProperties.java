package com.pm.feedservice.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuration properties for feed service.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "feed")
public record FeedServiceProperties(
        MlConfig ml,
        UserConfig user,
        MediaConfig media,
        AuthConfig auth,
        WebhookConfig webhook
) {
    /**
     * ML model service configuration.
     */
    public record MlConfig(
            String baseUrl,
            Duration connectTimeout,
            Duration responseTimeout
    ) {
        public MlConfig {
            if (baseUrl == null || baseUrl.isBlank()) {
                baseUrl = "http://localhost:5000";
            }
            if (connectTimeout == null) {
                connectTimeout = Duration.ofMillis(2000);
            }
            if (responseTimeout == null) {
                responseTimeout = Duration.ofSeconds(5);
            }
        }
    }

    /**
     * User service configuration.
     */
    public record UserConfig(
            String baseUrl,
            Duration connectTimeout,
            Duration responseTimeout
    ) {
        public UserConfig {
            if (baseUrl == null || baseUrl.isBlank()) {
                baseUrl = "http://localhost:8081";
            }
            if (connectTimeout == null) {
                connectTimeout = Duration.ofMillis(2000);
            }
            if (responseTimeout == null) {
                responseTimeout = Duration.ofSeconds(3);
            }
        }
    }

    /**
     * Media service configuration.
     */
    public record MediaConfig(
            String baseUrl,
            Duration connectTimeout,
            Duration responseTimeout
    ) {
        public MediaConfig {
            if (baseUrl == null || baseUrl.isBlank()) {
                baseUrl = "http://localhost:8082";
            }
            if (connectTimeout == null) {
                connectTimeout = Duration.ofMillis(2000);
            }
            if (responseTimeout == null) {
                responseTimeout = Duration.ofSeconds(4);
            }
        }
    }

    /**
     * Auth/JWT configuration.
     */
    public record AuthConfig(
            JwtConfig jwt,
            WebhookConfig webhook
    ) {
        public AuthConfig {
            if (jwt == null) {
                jwt = new JwtConfig(null);
            }
            if (webhook == null) {
                webhook = new WebhookConfig(null);
            }
        }

        public record JwtConfig(
                String secret
        ) {
            public JwtConfig {
                if (secret == null || secret.isBlank()) {
                    throw new IllegalArgumentException("JWT secret cannot be blank");
                }
            }
        }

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

    /**
     * Webhook validation configuration.
     */
    public record WebhookConfig(
            String secret,
            boolean validationEnabled
    ) {
        public WebhookConfig {
            if (secret == null || secret.isBlank()) {
                secret = "default-webhook-secret-change-in-production";
            }
        }
    }

    // Provide defaults for null nested records
    public FeedServiceProperties {
        if (ml == null) {
            ml = new MlConfig(null, null, null);
        }
        if (user == null) {
            user = new UserConfig(null, null, null);
        }
        if (media == null) {
            media = new MediaConfig(null, null, null);
        }
        if (auth == null) {
            auth = new AuthConfig(null, null);
        }
        if (webhook == null) {
            webhook = new WebhookConfig(null, true);
        }
    }
}
