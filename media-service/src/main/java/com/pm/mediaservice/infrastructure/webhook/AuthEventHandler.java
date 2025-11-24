package com.pm.mediaservice.infrastructure.webhook;

import com.pm.mediaservice.infrastructure.persistence.ReelJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles auth events received from auth-service
 */
@Service
public class AuthEventHandler {

    private static final Logger log = LoggerFactory.getLogger(AuthEventHandler.class);

    private final ReelJpaRepository reelRepository;

    public AuthEventHandler(ReelJpaRepository reelRepository) {
        this.reelRepository = reelRepository;
    }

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
                case PASSWORD_CHANGED:
                case EMAIL_VERIFIED:
                case TOKEN_REVOKED:
                case SESSION_TERMINATED:
                    // No action needed for media service
                    log.debug("ℹ️ Event {} received but no action needed", event.getEventType());
                    break;
                case USER_REGISTERED:
                    // No action needed - we don't store user entities
                    log.debug("ℹ️ User {} registered - no action needed in media service", event.getUserId());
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
     * Handle user deletion - delete all media from deleted user (GDPR compliance)
     */
    private void handleUserDeleted(AuthEventPayload event) {
        String userId = event.getUserId();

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
        String userId = event.getUserId();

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
        String userId = event.getUserId();

        log.info("✅ Account enabled for user: {}", userId);

        // For now, just log it. In the future, you could:
        // 1. Restore reel visibility to their original state
        // 2. Re-include them in public feeds

        var reels = reelRepository.findByCreator(userId, PageRequest.of(0, 1000));
        int reelCount = reels.getContent().size();

        log.info("ℹ️ User {} has {} reels that may need visibility restored", userId, reelCount);
    }
}

