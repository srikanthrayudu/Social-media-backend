package com.pm.userservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Represents a webhook event to be sent to external services.
 */
public class WebhookEvent {
    private final String id;
    private final String eventType;
    private final String source;
    private final Instant timestamp;
    private final Map<String, Object> payload;
    private final Long userId;

    public WebhookEvent(String eventType, Long userId, Map<String, Object> payload) {
        this.id = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.source = "user-service";
        this.timestamp = Instant.now();
        this.payload = payload;
        this.userId = userId;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getEventType() {
        return eventType;
    }

    public String getSource() {
        return source;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public Long getUserId() {
        return userId;
    }

    @Override
    public String toString() {
        return "WebhookEvent{" +
                "id='" + id + '\'' +
                ", eventType='" + eventType + '\'' +
                ", source='" + source + '\'' +
                ", timestamp=" + timestamp +
                ", userId=" + userId +
                '}';
    }
}

