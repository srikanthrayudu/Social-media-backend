package com.pm.messagingservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configuration properties for messaging service.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "messaging")
public record MessagingProperties(
        WebSocketConfig websocket,
        AuthConfig auth
) {
    /**
     * WebSocket configuration.
     */
    public record WebSocketConfig(
            List<String> allowedOrigins
    ) {
        public WebSocketConfig {
            if (allowedOrigins == null || allowedOrigins.isEmpty()) {
                allowedOrigins = List.of("http://localhost:3000", "http://localhost:5173");
            }
        }
    }

    /**
     * Auth webhook configuration.
     */
    public record AuthConfig(
            WebhookConfig webhook
    ) {
        public AuthConfig {
            if (webhook == null) {
                webhook = new WebhookConfig(null);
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

    // Provide defaults for null nested records
    public MessagingProperties {
        if (websocket == null) {
            websocket = new WebSocketConfig(null);
        }
        if (auth == null) {
            auth = new AuthConfig(null);
        }
    }
}

