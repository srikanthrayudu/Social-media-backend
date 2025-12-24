package com.pm.mediaservice.infrastructure.webhook;

import com.pm.mediaservice.infrastructure.persistence.ReelJpaRepository;
import io.micrometer.observation.annotation.Observed;
import jakarta.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles auth events received from auth-service
 */
@Service
@Observed(name = "media.auth.event.handler")
public class AuthEventHandler {

    private static final Logger log = LoggerFactory.getLogger(AuthEventHandler.class);

    private final ReelJpaRepository reelRepository;
    private final UserSyncReceiverController userCache;

    public AuthEventHandler(
            ReelJpaRepository reelRepository,
            @Nullable UserSyncReceiverController userCache) {
        this.reelRepository = reelRepository;
        this.userCache = userCache;
    }

    /**
     * Process received auth event
     */
    @Transactional
    public void handleAuthEvent(AuthEventPayload event) {
        log.info("📥 Received auth event: {} for user: {}", event.eventType(), event.userId());

        try {
            switch (event.eventType()) {
                case USER_DELETED -> handleUserDeleted(event);
                case ACCOUNT_DISABLED -> handleAccountDisabled(event);
                case ACCOUNT_ENABLED -> handleAccountEnabled(event);
                case USER_REGISTERED -> handleUserRegistered(event);
                case PASSWORD_CHANGED, EMAIL_VERIFIED, TOKEN_REVOKED, SESSION_TERMINATED -> {
                    // No action needed for media service
                    log.debug("ℹ️ Event {} received but no action needed", event.eventType());
                }
                default -> log.debug("No specific handler for event type: {}", event.eventType());
            }
        } catch (Exception e) {
            log.error("❌ Failed to handle auth event {}: {}", event.eventType(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Handle user registration - cache user data for validation
     */
    private void handleUserRegistered(AuthEventPayload event) {
        if (userCache == null) {
            log.warn("⚠️ UserCache not available, skipping user registration caching");
            return;
        }

        String userId = event.userId();
        Map<String, Object> metadata = event.metadata();

        if (metadata == null) {
            log.warn("⚠️ No metadata in USER_REGISTERED event for user: {}", userId);
            return;
        }

        // Create user data map for cache
        Map<String, Object> userData = new HashMap<>();
        userData.put("username", metadata.get("username"));
        userData.put("name", metadata.get("name"));
        userData.put("email", metadata.get("email"));
        userData.put("active", true); // Newly registered users are active

        // Manually cache the user data using the UserSyncEventPayload structure
        UserSyncEventPayload syncEvent = new UserSyncEventPayload(
                event.eventId(),
                UserSyncEventType.USER_CREATED,
                userId,
                event.timestamp(),
                userData);

        // Process the sync event to cache the user
        userCache.handleUserSyncEventDirectly(syncEvent);

        log.info("✅ User {} registered and cached from auth event", userId);
    }

    /**
     * Handle user deletion - delete all media from deleted user (GDPR compliance)
     */
    private void handleUserDeleted(AuthEventPayload event) {
        String userId = event.userId();

        log.info("🗑️ Processing USER_DELETED event for user: {}", userId);

        // Find all reels by this creator
        var reels = reelRepository.findByCreator(userId, PageRequest.of(0, 1000));
        int reelCount = reels.getContent().size();

        if (reelCount > 0) {
            log.info("📊 Found {} reels to delete for user: {}", reelCount, userId);

            // Delete all reels from this user
            reelRepository.deleteAll(reels.getContent());

            log.info("✅ Deleted {} reels for user {} (GDPR compliance)", reelCount, userId);
        } else {
            log.info("ℹ️ No reels found for deleted user: {}", userId);
        }
    }

    /**
     * Handle account disabled - could mark reels as private/hidden
     */
    private void handleAccountDisabled(AuthEventPayload event) {
        String userId = event.userId();

        log.info("⛔ Account disabled for user: {}", userId);

        // For now, just log it. In the future, you could:
        // 1. Mark all reels from this user as PRIVATE
        // 2. Exclude them from public feeds
        // 3. Add a "disabled_creator" flag

        var reels = reelRepository.findByCreator(userId, PageRequest.of(0, 1000));
        int reelCount = reels.getContent().size();

        log.info("ℹ️ User {} has {} reels that may need visibility updates", userId, reelCount);
    }

    /**
     * Handle account enabled - could restore reel visibility
     */
    private void handleAccountEnabled(AuthEventPayload event) {
        String userId = event.userId();

        log.info("✅ Account enabled for user: {}", userId);

        // For now, just log it. In the future, you could:
        // 1. Restore reel visibility to their original state
        // 2. Re-include them in public feeds

        var reels = reelRepository.findByCreator(userId, PageRequest.of(0, 1000));
        int reelCount = reels.getContent().size();

        log.info("ℹ️ User {} has {} reels that may need visibility restored", userId, reelCount);
    }
}
