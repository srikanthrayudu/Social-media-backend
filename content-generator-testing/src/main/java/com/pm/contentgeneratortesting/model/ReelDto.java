package com.pm.contentgeneratortesting.model;

import java.time.Instant;
import java.util.List;

/**
 * DTO matching the ReelResponse from media-service
 * Updated to include language, visibility, and location fields
 */
public record ReelDto(
        Long id,
        String creatorId,
        String title,
        String description,
        String type,
        String mediaUrl,
        String thumbnailUrl,
        List<String> hashtags,
        List<String> tags,
        List<String> categoryBoxes,
        Instant uploadTimestamp,
        long duration,
        String durationUnit,
        String language,
        String visibility,
        String location,
        long views,
        long likes,
        long shares,
        double score,
        String status
) {}

