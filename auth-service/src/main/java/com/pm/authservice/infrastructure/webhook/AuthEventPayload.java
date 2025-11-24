package com.pm.authservice.infrastructure.webhook;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Event payload for authentication events
 */
public class AuthEventPayload {
    private String eventId;
    private AuthEventType eventType;
    private String userId;
    private Instant timestamp;
    private Map<String, Object> metadata;

    public AuthEventPayload() {
        this.eventId = UUID.randomUUID().toString();
        this.timestamp = Instant.now();
        this.metadata = new HashMap<>();
    }

    public AuthEventPayload(AuthEventType eventType, String userId) {
        this();
        this.eventType = eventType;
        this.userId = userId;
    }

    public AuthEventPayload(AuthEventType eventType, String userId, Map<String, Object> metadata) {
        this(eventType, userId);
        this.metadata = metadata != null ? new HashMap<>(metadata) : new HashMap<>();
    }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final AuthEventPayload payload = new AuthEventPayload();

        public Builder eventType(AuthEventType eventType) {
            payload.eventType = eventType;
            return this;
        }

        public Builder userId(String userId) {
            payload.userId = userId;
            return this;
        }

        public Builder metadata(String key, Object value) {
            payload.metadata.put(key, value);
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            if (metadata != null) {
                payload.metadata.putAll(metadata);
            }
            return this;
        }

        public AuthEventPayload build() {
            if (payload.eventType == null || payload.userId == null) {
                throw new IllegalStateException("eventType and userId are required");
            }
            return payload;
        }
    }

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

    @Override
    public String toString() {
        return "AuthEventPayload{" +
                "eventId='" + eventId + '\'' +
                ", eventType=" + eventType +
                ", userId='" + userId + '\'' +
                ", timestamp=" + timestamp +
                ", metadata=" + metadata +
                '}';
    }
}

