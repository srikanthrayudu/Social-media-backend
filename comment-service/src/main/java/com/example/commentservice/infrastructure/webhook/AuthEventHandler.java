package com.example.commentservice.infrastructure.webhook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles auth events received from auth-service
 */
@Service
public class AuthEventHandler {

    private static final Logger log = LoggerFactory.getLogger(AuthEventHandler.class);

    /**
     * Process received auth event
     */
    @Transactional
    public void handleAuthEvent(AuthEventPayload event) {
        log.info("📥 Received auth event: {} for user: {}", event.getEventType(), event.getUserId());

        try {
            switch (event.getEventType()) {
                case USER_DELETED:
                    handleUserDeleted(event);
                    break;
                case ACCOUNT_DISABLED:
                    handleAccountDisabled(event);
                    break;
                case ACCOUNT_ENABLED:
                    handleAccountEnabled(event);
                    break;
                case USER_REGISTERED:
                    handleUserRegistered(event);
                    break;
                case PASSWORD_CHANGED:
                case EMAIL_VERIFIED:
                case TOKEN_REVOKED:
                case SESSION_TERMINATED:
                case ACCOUNT_LOCKED:
                case ACCOUNT_UNLOCKED:
                    // No action needed for comment service
                    log.debug("ℹ️ Event {} received but no action needed", event.getEventType());
                    break;
                default:
                    log.debug("No specific handler for event type: {}", event.getEventType());
            }

            log.info("✅ Auth event processed successfully: {}", event.getEventType());

        } catch (Exception e) {
            log.error("❌ Failed to process auth event: {}", event.getEventType(), e);
            throw e;
        }
    }

    private void handleUserDeleted(AuthEventPayload event) {
        String userId = event.getUserId();
        log.info("🗑️ Handling user deletion for userId: {}", userId);

        // TODO: Implement user deletion logic
        // - Mark all comments by this user as deleted or anonymous
        // - Clean up any cached user data
        // - Update comment author information

        log.info("User deletion handled for userId: {}", userId);
    }

    private void handleAccountDisabled(AuthEventPayload event) {
        String userId = event.getUserId();
        log.info("🚫 Handling account disabled for userId: {}", userId);

        // TODO: Implement account disabled logic
        // - Hide or mark comments as from disabled account
        // - Invalidate any cached user permissions

        log.info("Account disabled handled for userId: {}", userId);
    }

    private void handleAccountEnabled(AuthEventPayload event) {
        String userId = event.getUserId();
        log.info("✅ Handling account enabled for userId: {}", userId);

        // TODO: Implement account enabled logic
        // - Restore visibility of comments
        // - Update cached user status

        log.info("Account enabled handled for userId: {}", userId);
    }

    private void handleUserRegistered(AuthEventPayload event) {
        String userId = event.getUserId();
        log.info("👤 Handling user registration for userId: {}", userId);

        // TODO: Implement user registration logic
        // - Initialize user comment metadata
        // - Set up user-specific comment settings

        log.info("User registration handled for userId: {}", userId);
    }
}

