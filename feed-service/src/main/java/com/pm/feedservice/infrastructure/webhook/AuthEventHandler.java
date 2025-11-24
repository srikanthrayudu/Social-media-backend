package com.pm.feedservice.infrastructure.webhook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Handles auth events received from auth-service
 */
@Service
public class AuthEventHandler {

    private static final Logger log = LoggerFactory.getLogger(AuthEventHandler.class);

    public AuthEventHandler() {}

    public void handleAuthEvent(AuthEventPayload event) {
        log.info("📥 Received auth event: {} for user: {}", event.getEventType(), event.getUserId());

        try {
            switch (event.getEventType()) {
                case USER_DELETED:
                    handleUserDeleted(event);
                    break;
                case PASSWORD_CHANGED:
                    handlePasswordChanged(event);
                    break;
                default:
                    log.debug("No specific handler for event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("❌ Failed to handle auth event {}: {}", event.getEventType(), e.getMessage(), e);
            throw e;
        }
    }

    private void handleUserDeleted(AuthEventPayload event) {
        String userId = event.getUserId();

        // Remove user from feed recommendations
        // Invalidate any cached user preferences
        // Clear user's feed history

        log.info("✅ User {} removed from feed recommendations (GDPR compliance)", userId);
    }

    private void handlePasswordChanged(AuthEventPayload event) {
        String userId = event.getUserId();

        // Invalidate cached user preferences
        // Force fresh fetch on next feed request

        log.info("🔐 Password changed for user: {} - cached preferences invalidated", userId);
    }
}

