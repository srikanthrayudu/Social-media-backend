package com.pm.userservice.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for user service.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 * Uses Jakarta Validation annotations for validation.
 */
@Validated
@ConfigurationProperties(prefix = "app")
public record UserServiceProperties(
        @Valid @NotNull AuthConfig auth,
        @Valid @NotNull WebhookConfig webhook,
        @Valid @NotNull ServicesConfig services
) {
    /**
     * Auth/JWT configuration.
     */
    public record AuthConfig(
            @Valid @NotNull JwtConfig jwt,
            @Valid @NotNull WebhookSecretConfig webhook
    ) {
        public AuthConfig {
            if (jwt == null) {
                jwt = new JwtConfig("change-me-in-production-jwt-secret");
            }
            if (webhook == null) {
                webhook = new WebhookSecretConfig("default-webhook-secret-change-me-in-production");
            }
        }

        public record JwtConfig(
                @NotBlank String secret
        ) {}

        public record WebhookSecretConfig(
                @NotBlank String secret
        ) {
            public WebhookSecretConfig {
                if (secret == null || secret.isBlank()) {
                    secret = "default-webhook-secret-change-me-in-production";
                }
            }
        }
    }

    /**
     * Webhook configuration.
     */
    public record WebhookConfig(
            @NotBlank String secret,
            boolean enabled
    ) {
        public WebhookConfig {
            if (secret == null || secret.isBlank()) {
                secret = "default-webhook-secret-change-in-production";
            }
        }
    }

    /**
     * External services configuration.
     */
    public record ServicesConfig(
            @NotBlank String feedServiceUrl,
            @NotBlank String messagingServiceUrl,
            @NotBlank String socialGraphServiceUrl
    ) {
        public ServicesConfig {
            if (feedServiceUrl == null || feedServiceUrl.isBlank()) {
                feedServiceUrl = "http://feed-service:8083";
            }
            if (messagingServiceUrl == null || messagingServiceUrl.isBlank()) {
                messagingServiceUrl = "http://messaging-service:8084";
            }
            if (socialGraphServiceUrl == null || socialGraphServiceUrl.isBlank()) {
                socialGraphServiceUrl = "http://social-graph-service:8086";
            }
        }
    }

    // Provide defaults for null nested records
    public UserServiceProperties {
        if (auth == null) {
            auth = new AuthConfig(null, null);
        }
        if (webhook == null) {
            webhook = new WebhookConfig(null, true);
        }
        if (services == null) {
            services = new ServicesConfig(null, null, null);
        }
    }
}
