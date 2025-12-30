package com.example.socialgraphservice.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for social graph service integrations.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "services")
public record SocialGraphIntegrationProperties(
        UserServiceConfig userService,
        FeedServiceConfig feedService,
        WebhookConfig webhook
) {
    /**
     * User service integration configuration.
     */
    public record UserServiceConfig(
            String url
    ) {
        public UserServiceConfig {
            if (url == null || url.isBlank()) {
                url = "http://localhost:8081";
            }
        }
    }

    /**
     * Feed service integration configuration.
     */
    public record FeedServiceConfig(
            String url
    ) {
        public FeedServiceConfig {
            if (url == null || url.isBlank()) {
                url = "http://localhost:8083";
            }
        }
    }

    /**
     * Webhook configuration for incoming events.
     */
    public record WebhookConfig(
            String authSecret,
            String userSyncSecret
    ) {
        public WebhookConfig {
            if (authSecret == null || authSecret.isBlank()) {
                authSecret = "production-auth-webhook-secret-2025";
            }
            if (userSyncSecret == null || userSyncSecret.isBlank()) {
                userSyncSecret = "production-user-sync-webhook-secret-2025";
            }
        }
    }
}

