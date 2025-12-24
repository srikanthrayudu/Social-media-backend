package com.pm.messagingservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Map;

public record AuthEventPayload(
        String eventId,
        AuthEventType eventType,
        String userId,
        Instant timestamp,
        Map<String, Object> metadata) {
    // Canonical constructor handled by record

    // Getters for compatibility if needed (but prefer direct access)
    public String getEventId() {
        return eventId();
    }

    public AuthEventType getEventType() {
        return eventType();
    }

    public String getUserId() {
        return userId();
    }

    public Instant getTimestamp() {
        return timestamp();
    }

    public Map<String, Object> getMetadata() {
        return metadata();
    }
}
