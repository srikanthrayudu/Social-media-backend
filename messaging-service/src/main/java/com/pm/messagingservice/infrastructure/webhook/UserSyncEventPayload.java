package com.pm.messagingservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Map;

public record UserSyncEventPayload(
        String eventId,
        UserSyncEventType eventType,
        String userId,
        Instant timestamp,
        Map<String, Object> userData) {
    // Canonical constructor handled by record

    // Getters for compatibility if needed
    public String getEventId() {
        return eventId();
    }

    public UserSyncEventType getEventType() {
        return eventType();
    }

    public String getUserId() {
        return userId();
    }

    public Instant getTimestamp() {
        return timestamp();
    }

    public Map<String, Object> getUserData() {
        return userData();
    }
}
