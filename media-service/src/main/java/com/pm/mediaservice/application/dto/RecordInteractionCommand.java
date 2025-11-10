package com.pm.mediaservice.application.dto;

/**
 * Application DTO for recording interactions
 */
public record RecordInteractionCommand(
        Long reelId,
        InteractionType type
) {
    public enum InteractionType {
        VIEW, LIKE, SHARE
    }
}

