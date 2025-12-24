package com.pm.authservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Event payload for authentication events
 * Converted to record for Java 25 migration.
 */
public record AuthEventPayload(
        String eventId,
        AuthEventType eventType,
        String userId,
        Instant timestamp,
        Map<String, Object> metadata) {
    /**
     * Compact constructor for validation and defaults
     */
    public AuthEventPayload {
        if (eventId == null) {
            eventId = UUID.randomUUID().toString();
        }
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }

    /**
     * Static builder class for backward compatibility during migration
     */
    public static class Builder {
        private String eventId = UUID.randomUUID().toString();
        private AuthEventType eventType;
        private String userId;
        private Instant timestamp = Instant.now();
        private Map<String, Object> metadata = new java.util.HashMap<>();

        public Builder eventType(AuthEventType eventType) {
            this.eventType = eventType;
            return this;
        }

        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public Builder metadata(String key, Object value) {
            this.metadata.put(key, value);
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            if (metadata != null) {
                this.metadata.putAll(metadata);
            }
            return this;
        }

        public AuthEventPayload build() {
            if (eventType == null || userId == null) {
                throw new IllegalStateException("eventType and userId are required");
            }
            return new AuthEventPayload(eventId, eventType, userId, timestamp, metadata);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
