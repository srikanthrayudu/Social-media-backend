package com.pm.userservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Represents a webhook event to be sent to external services.
 */
public record WebhookEvent(
        String id,
        String eventType,
        String source,
        Instant timestamp,
        Map<String, Object> payload,
        Long userId) {
    public WebhookEvent(String eventType, Long userId, Map<String, Object> payload) {
        this(UUID.randomUUID().toString(), eventType, "user-service", Instant.now(), payload, userId);
    }
}
