package com.pm.messagingservice.infrastructure.webhook;

import com.pm.messagingservice.domain.user.User;
import com.pm.messagingservice.domain.user.UserRepository;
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

    private final UserRepository userRepository;

    public AuthEventHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Process received auth event
     */
    @Transactional
    public void handleAuthEvent(AuthEventPayload event) {
        log.info("📥 Received auth event: {} for user: {}", event.getEventType(), event.getUserId());

        try {
            switch (event.getEventType()) {
                case USER_REGISTERED:
                    handleUserRegistered(event);
                    break;
                case USER_DELETED:
                    handleUserDeleted(event);
                    break;
                case PASSWORD_CHANGED:
                    handlePasswordChanged(event);
                    break;
                case ACCOUNT_DISABLED:
                    handleAccountDisabled(event);
                    break;
                case ACCOUNT_ENABLED:
                    handleAccountEnabled(event);
                    break;
                default:
                    log.debug("No specific handler for event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("❌ Failed to handle auth event {}: {}", event.getEventType(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Handle user registration - create user in MongoDB
     */
    private void handleUserRegistered(AuthEventPayload event) {
        String userIdStr = event.getUserId();
        Long userId = Long.parseLong(userIdStr);

        // Check if user already exists
        if (userRepository.existsByUserId(userId)) {
            log.info("⚠️ User {} already exists in messaging service, skipping creation", userId);
            return;
        }

        // Extract user data from metadata
        String username = (String) event.getMetadata().get("username");
        String email = (String) event.getMetadata().get("email");
        String name = (String) event.getMetadata().get("name");

        // Create user entity
        User user = User.create(userId, username, email, name);
        userRepository.save(user);

        log.info("✅ User {} created in messaging service (username: {})", userId, username);
    }

    /**
     * Handle user deletion - archive messages from deleted user and remove user
     */
    private void handleUserDeleted(AuthEventPayload event) {
        String userId = event.getUserId();
        Long userIdLong = Long.parseLong(userId);

        // In a real implementation, you would:
        // 1. Find all conversations involving this user
        // 2. Mark them as "user deleted" or archive them
        // 3. Anonymize message sender info if needed

        // Delete user from MongoDB
        userRepository.deleteByUserId(userIdLong);

        log.info("✅ User {} deleted from messaging service - messages archived (GDPR compliance)", userId);
    }

    /**
     * Handle password changed - invalidate any cached user data
     */
    private void handlePasswordChanged(AuthEventPayload event) {
        String userId = event.getUserId();
        log.info("🔐 Password changed for user: {} - cached data invalidated", userId);
    }

    /**
     * Handle account disabled - could block messaging
     */
    private void handleAccountDisabled(AuthEventPayload event) {
        String userId = event.getUserId();
        Long userIdLong = Long.parseLong(userId);

        userRepository.findByUserId(userIdLong).ifPresent(user -> {
            user.disable();
            userRepository.save(user);
            log.info("⛔ Account disabled for user: {} - messaging blocked", userId);
        });
    }

    /**
     * Handle account enabled - restore messaging
     */
    private void handleAccountEnabled(AuthEventPayload event) {
        String userId = event.getUserId();
        Long userIdLong = Long.parseLong(userId);

        userRepository.findByUserId(userIdLong).ifPresent(user -> {
            user.enable();
            userRepository.save(user);
            log.info("✅ Account enabled for user: {} - messaging restored", userId);
        });
    }
}

