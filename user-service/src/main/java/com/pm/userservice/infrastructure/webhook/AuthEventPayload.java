package com.pm.userservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Map;

/**
 * Auth event payload received from auth-service
 */
public class AuthEventPayload {
    private String eventId;
    private AuthEventType eventType;
    private String userId;
    private Instant timestamp;
    private Map<String, Object> metadata;

    // Constructors
    public AuthEventPayload() {}

    // Getters and Setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public AuthEventType getEventType() {
        return eventType;
    }

    public void setEventType(AuthEventType eventType) {
        this.eventType = eventType;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}

