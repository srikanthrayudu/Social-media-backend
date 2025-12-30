package com.pm.messagingservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

/**
 * Configuration properties for messaging service.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 * Uses Duration for all time-based settings to support scaling.
 */
@ConfigurationProperties(prefix = "messaging")
public record MessagingProperties(
        WebSocketConfig websocket,
        AuthConfig auth,
        JwtConfig jwt,
        ServicesConfig services,
        UserSyncConfig userSync,
        CacheConfig cache,
        SchedulingConfig scheduling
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

    /**
     * JWT configuration for token validation.
     */
    public record JwtConfig(
            String secret
    ) {
        public JwtConfig {
            if (secret == null || secret.isBlank()) {
                secret = "default-secret-at-least-32-characters-long-!!!!";
            }
        }
    }

    /**
     * External services configuration.
     */
    public record ServicesConfig(
            UserServiceConfig userService
    ) {
        public ServicesConfig {
            if (userService == null) {
                userService = new UserServiceConfig(null);
            }
        }

        public record UserServiceConfig(
                String url
        ) {
            public UserServiceConfig {
                if (url == null || url.isBlank()) {
                    url = "http://user-service:8081";
                }
            }
        }
    }

    /**
     * User sync webhook configuration.
     */
    public record UserSyncConfig(
            String webhookSecret
    ) {
        public UserSyncConfig {
            if (webhookSecret == null || webhookSecret.isBlank()) {
                webhookSecret = "default-webhook-secret-change-me";
            }
        }
    }

    /**
     * Cache configuration with Duration-based TTL for scaling.
     */
    public record CacheConfig(
            Duration userCacheTtl,
            Duration cleanupInterval,
            int maxUserCacheSize
    ) {
        public CacheConfig {
            if (userCacheTtl == null) {
                userCacheTtl = Duration.ofMinutes(30);
            }
            if (cleanupInterval == null) {
                cleanupInterval = Duration.ofMinutes(5);
            }
            if (maxUserCacheSize <= 0) {
                maxUserCacheSize = 10000;
            }
        }
    }

    /**
     * Scheduling configuration with Duration-based intervals for scaling.
     */
    public record SchedulingConfig(
            Duration initialDelay,
            Duration fixedRate
    ) {
        public SchedulingConfig {
            if (initialDelay == null) {
                initialDelay = Duration.ofSeconds(30);
            }
            if (fixedRate == null) {
                fixedRate = Duration.ofMinutes(5);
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
        if (jwt == null) {
            jwt = new JwtConfig(null);
        }
        if (services == null) {
            services = new ServicesConfig(null);
        }
        if (userSync == null) {
            userSync = new UserSyncConfig(null);
        }
        if (cache == null) {
            cache = new CacheConfig(null, null, 0);
        }
        if (scheduling == null) {
            scheduling = new SchedulingConfig(null, null);
        }
    }
}

