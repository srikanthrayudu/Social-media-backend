package com.pm.messagingservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Map;

public class UserSyncEventPayload {
    private String eventId;
    private UserSyncEventType eventType;
    private String userId;
    private Instant timestamp;
    private Map<String, Object> userData;

    public UserSyncEventPayload() {}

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

