package com.pm.mediaservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Map;

/**
 * User sync event payload received from user-service
 * Modernized to Java 25 Record
 */
public record UserSyncEventPayload(
        String eventId,
        UserSyncEventType eventType,
        String userId,
        Instant timestamp,
        Map<String, Object> userData) {
    // Canonical constructor handled by record
}
