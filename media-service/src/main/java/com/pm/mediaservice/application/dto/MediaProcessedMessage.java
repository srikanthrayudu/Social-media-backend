package com.pm.mediaservice.application.dto;

import java.io.Serializable;

/**
 * Message payload for media processed event
 * Sent to ml-model and feed-service when media is ready
 */
public record MediaProcessedMessage(
        String reelId,
        String videoUrl,
        String thumbnailUrl,
        String creatorId,
        Long duration,
        String category,
        String status,
        String errorMessage) implements Serializable {
    // Convenience constructor for backward compatibility or ease of use
    public MediaProcessedMessage(String reelId, String videoUrl, String thumbnailUrl,
            String creatorId, Long duration, String category, String status) {
        this(reelId, videoUrl, thumbnailUrl, creatorId, duration, category, status, null);
    }
}
