package com.pm.userservice.infrastructure.webhook;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Payload for user sync webhook events
 */
public class UserSyncEventPayload {
    private String eventId;
    private UserSyncEventType eventType;
    private String userId;
    private Instant timestamp;
    private Map<String, Object> userData;

    public UserSyncEventPayload() {
        this.eventId = UUID.randomUUID().toString();
        this.timestamp = Instant.now();
        this.userData = new HashMap<>();
    }

    public UserSyncEventPayload(UserSyncEventType eventType, String userId) {
        this();
        this.eventType = eventType;
        this.userId = userId;
    }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final UserSyncEventPayload payload = new UserSyncEventPayload();

        public Builder eventType(UserSyncEventType eventType) {
            payload.eventType = eventType;
            return this;
        }

        public Builder userId(String userId) {
            payload.userId = userId;
            return this;
        }

        public Builder userData(String key, Object value) {
            payload.userData.put(key, value);
            return this;
        }

        public Builder allUserData(Map<String, Object> data) {
            if (data != null) {
                payload.userData.putAll(data);
            }
            return this;
        }

        public UserSyncEventPayload build() {
            if (payload.eventType == null || payload.userId == null) {
                throw new IllegalStateException("eventType and userId are required");
            }
            return payload;
        }
    }

    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public UserSyncEventType getEventType() { return eventType; }
    public void setEventType(UserSyncEventType eventType) { this.eventType = eventType; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public Map<String, Object> getUserData() { return userData; }
    public void setUserData(Map<String, Object> userData) { this.userData = userData; }
}

