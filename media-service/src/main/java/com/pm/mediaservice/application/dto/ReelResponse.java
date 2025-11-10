package com.pm.mediaservice.application.dto;

import java.time.Instant;
import java.util.List;

/**
 * Application DTO for reel responses
 */
public record ReelResponse(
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

