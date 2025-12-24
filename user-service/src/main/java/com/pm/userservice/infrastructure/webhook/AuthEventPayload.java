package com.pm.userservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Map;

/**
 * Auth event payload received from auth-service
 * Converted to record for Java 25 migration.
 */
public record AuthEventPayload(
        String eventId,
        AuthEventType eventType,
        String userId,
        Instant timestamp,
        Map<String, Object> metadata) {
}
