package com.pm.mediaservice.application.dto;

import java.util.List;

/**
 * Application DTO for uploading reels
 * Uses userId for consistency across services
 */
public record UploadReelCommand(
        String userId,
        String title,
        String description,
        List<String> hashtags,
        List<String> tags,
        List<String> categoryBoxes,
        String language,
        String visibility,
        String location
) {}

