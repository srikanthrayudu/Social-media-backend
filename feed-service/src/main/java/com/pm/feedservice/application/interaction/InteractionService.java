package com.pm.feedservice.application.interaction;

import com.pm.feedservice.application.dto.InteractionRequest;
import com.pm.feedservice.domain.interaction.InteractionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Handles user interactions with feed items (likes, shares, views, etc.)
 */
@Service
public class InteractionService {
    private static final Logger log = LoggerFactory.getLogger(InteractionService.class);

    /**
     * Process a user interaction with a reel.
     */
    public void processInteraction(InteractionRequest request) {
        log.info("Processing interaction: userId={}, reelId={}, type={}",
                request.getUserId(), request.getReelId(), request.getType());

        // Placeholder for interaction processing logic
        // In a full implementation, this would:
        // 1. Validate the interaction
        // 2. Update analytics/metrics
        // 3. Potentially update ML model feedback
        // 4. Update user preferences
    }

    /**
     * Record a user interaction from request (alias for processInteraction).
     */
    public void recordInteraction(InteractionRequest request) {
        processInteraction(request);
    }

    /**
     * Record a specific interaction type.
     */
    public void recordInteraction(String userId, String reelId, InteractionType type, Object value) {
        log.debug("Recording interaction: user={}, reel={}, type={}, value={}",
                userId, reelId, type, value);
        // Placeholder for recording logic
    }
}

