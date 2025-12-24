package com.pm.mediaservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Map;

/**
 * Auth event payload received from auth-service
 * Modernized to Java 25 Record
 */
public record AuthEventPayload(
        String eventId,
        AuthEventType eventType,
        String userId,
        Instant timestamp,
        Map<String, Object> metadata) {
    // Canonical constructor handled by record
}
