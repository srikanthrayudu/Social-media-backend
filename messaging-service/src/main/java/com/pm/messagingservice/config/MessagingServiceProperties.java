package com.pm.messagingservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for messaging service.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "messaging")
public record MessagingServiceProperties(
        WebSocketConfig websocket,
        RedisConfig redis,
        WebhookConfig webhook
) {
    /**
     * WebSocket configuration.
     */
    public record WebSocketConfig(
            String endpoint,
            int messageBrokerPort
    ) {
        public WebSocketConfig {
            if (endpoint == null || endpoint.isBlank()) {
                endpoint = "/ws";
            }
            if (messageBrokerPort <= 0) {
                messageBrokerPort = 61613;
            }
        }
    }

    /**
     * Redis configuration for caching.
     */
    public record RedisConfig(
            int cacheTimeToLiveMinutes
    ) {
        public RedisConfig {
            if (cacheTimeToLiveMinutes <= 0) {
                cacheTimeToLiveMinutes = 60;
            }
        }
    }

    /**
     * Webhook configuration for event notifications.
     */
    public record WebhookConfig(
            String secret,
            boolean enabled
    ) {
        public WebhookConfig {
            if (secret == null || secret.isBlank()) {
                secret = "default-webhook-secret";
            }
        }
    }
}

