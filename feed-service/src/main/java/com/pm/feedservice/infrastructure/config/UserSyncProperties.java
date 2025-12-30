package com.pm.feedservice.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuration properties for user sync in feed service.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 * Uses Duration for all time-based settings to support scaling.
 */
@ConfigurationProperties(prefix = "user.sync")
public record UserSyncProperties(
        WebhookConfig webhook,
        CacheConfig cache,
        SchedulingConfig scheduling
) {
    /**
     * Webhook configuration for user sync events.
     */
    public record WebhookConfig(
            String secret
    ) {
        public WebhookConfig {
            if (secret == null || secret.isBlank()) {
                secret = "default-webhook-secret-change-me";
            }
        }
    }

    /**
     * Cache configuration with Duration-based TTL for scaling.
     */
    public record CacheConfig(
            Duration ttl,
            Duration cleanupInterval,
            int maxSize
    ) {
        public CacheConfig {
            if (ttl == null) {
                ttl = Duration.ofMinutes(30);
            }
            if (cleanupInterval == null) {
                cleanupInterval = Duration.ofMinutes(5);
            }
            if (maxSize <= 0) {
                maxSize = 10000;
            }
        }
    }

    /**
     * Scheduling configuration with Duration-based intervals for scaling.
     */
    public record SchedulingConfig(
            Duration initialDelay,
            Duration fixedRate,
            Duration retryDelay,
            int maxRetries
    ) {
        public SchedulingConfig {
            if (initialDelay == null) {
                initialDelay = Duration.ofSeconds(10);
            }
            if (fixedRate == null) {
                fixedRate = Duration.ofMinutes(1);
            }
            if (retryDelay == null) {
                retryDelay = Duration.ofSeconds(5);
            }
            if (maxRetries <= 0) {
                maxRetries = 3;
            }
        }
    }

    // Provide defaults for null nested records
    public UserSyncProperties {
        if (webhook == null) {
            webhook = new WebhookConfig(null);
        }
        if (cache == null) {
            cache = new CacheConfig(null, null, 0);
        }
        if (scheduling == null) {
            scheduling = new SchedulingConfig(null, null, null, 0);
        }
    }
}

