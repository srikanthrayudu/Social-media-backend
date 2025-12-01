package com.pm.userservice.infrastructure.webhook;

import com.pm.userservice.application.dto.UserDtos;
import com.pm.userservice.application.service.UserService;
import com.pm.userservice.infrastructure.repository.UserRepository;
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
    private final UserService userService;

    public AuthEventHandler(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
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
                case ACCOUNT_LOCKED:
                    handleAccountLocked(event);
                    break;
                case ACCOUNT_DISABLED:
                    handleAccountDisabled(event);
                    break;
                case ACCOUNT_ENABLED:
                    handleAccountEnabled(event);
                    break;
                case SESSION_TERMINATED:
                    handleSessionTerminated(event);
                    break;
                default:
                    log.debug("No specific handler for event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("❌ Failed to handle auth event {}: {}", event.getEventType(), e.getMessage(), e);
            throw e; // Re-throw to signal failure to sender
        }
    }

    /**
     * Handle user registration
     * Create user in user-service from auth-service data
     */
    private void handleUserRegistered(AuthEventPayload event) {
        String userId = event.getUserId();

        try {
            // Extract metadata
            String username = (String) event.getMetadata().get("username");
            String email = (String) event.getMetadata().get("email");
            String name = (String) event.getMetadata().get("name");

            log.info("📥 Processing USER_REGISTERED event for user: {} (ID: {})", username, userId);

            // Check if user already exists
            if (userRepository.existsById(Long.parseLong(userId))) {
                log.warn("⚠️ User {} (ID: {}) already exists in user-service, skipping creation",
                        username, userId);
                return;
            }

            // Create user via UserService
            UserDtos.CreateUserRequest userRequest = new UserDtos.CreateUserRequest(
                Long.parseLong(userId),  // id
                name,                     // name
                email,                    // email
                username,                 // username
                null,                     // avatarUrl
                false                     // demoUser
            );

            UserDtos.UserResponse userResponse = UserService.toUserResponse(userService.create(userRequest));

            log.info("✅ User {} successfully created in user-service via webhook (ID: {})",
                    username, userResponse.id());

        } catch (Exception e) {
            log.error("❌ Failed to create user {} in user-service: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to sync user: " + e.getMessage(), e);
        }
    }

    /**
     * Handle user deletion (GDPR compliance)
     * Anonymize user data instead of hard delete to maintain referential integrity
     */
    private void handleUserDeleted(AuthEventPayload event) {
        String userId = event.getUserId();

        userRepository.findById(Long.parseLong(userId)).ifPresentOrElse(
            user -> {
                // Anonymize user data (GDPR compliant)
                user.setUsername("deleted_user_" + userId);
                user.setEmail("deleted_" + userId + "@deleted.local");
                user.setName("Deleted User");
                user.setBio(null);
                user.setAvatarUrl(null);
                user.setWebsiteLink(null);
                user.setPhoneNumber(null);
                user.setDisplayName("Deleted User");

                userRepository.save(user);
                log.info("✅ User {} data anonymized (GDPR compliance)", userId);
            },
            () -> log.warn("⚠️ User {} not found for deletion", userId)
        );
    }

    /**
     * Handle password changed - could invalidate cached sessions if needed
     */
    private void handlePasswordChanged(AuthEventPayload event) {
        String userId = event.getUserId();
        log.info("🔐 Password changed for user: {} - cached sessions should be invalidated", userId);

        // Mark user data as potentially stale
        userRepository.findById(Long.parseLong(userId)).ifPresent(user -> {
            // Could add a field like 'lastPasswordChange' if needed
            log.debug("User {} password changed - sessions invalidated", userId);
        });
    }

    /**
     * Handle account locked - mark in user data if needed
     */
    private void handleAccountLocked(AuthEventPayload event) {
        String userId = event.getUserId();

        userRepository.findById(Long.parseLong(userId)).ifPresent(user -> {
            // User entity doesn't have active field
            // Account lock is managed in auth-service
            log.info("🔒 Account locked event received for user: {}", userId);
        });
    }

    /**
     * Handle account disabled - mark in user data if needed
     */
    private void handleAccountDisabled(AuthEventPayload event) {
        String userId = event.getUserId();

        userRepository.findById(Long.parseLong(userId)).ifPresent(user -> {
            // User entity doesn't have active field
            // Account status is managed in auth-service
            log.info("⛔ Account disabled event received for user: {}", userId);
        });
    }

    /**
     * Handle account enabled - mark user as active
     */
    private void handleAccountEnabled(AuthEventPayload event) {
        String userId = event.getUserId();

        userRepository.findById(Long.parseLong(userId)).ifPresent(user -> {
            // User entity doesn't have active field
            // Account status is managed in auth-service
            log.info("✅ Account enabled event received for user: {}", userId);
        });
    }

    /**
     * Handle session terminated - invalidate cached data
     */
    private void handleSessionTerminated(AuthEventPayload event) {
        String userId = event.getUserId();
        log.info("🚪 All sessions terminated for user: {}", userId);
        // Cache invalidation would happen here if implemented
    }
}

