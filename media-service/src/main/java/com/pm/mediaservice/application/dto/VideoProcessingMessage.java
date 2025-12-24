package com.pm.mediaservice.application.dto;

import java.io.Serializable;

/**
 * Message payload for video processing queue
 */
public record VideoProcessingMessage(
        String reelId,
        String videoUrl,
        String creatorId,
        Long duration,
        String category) implements Serializable {
}
