package com.pm.contentgeneratortesting.model;

import java.time.Instant;
import java.util.List;

public record ReelDto(
        Long id,
        String creatorId,
        String title,
        String description,
        String mediaUrl,
        String thumbnailUrl,
        List<String> hashtags,
        List<String> tags,
        List<String> categoryBoxes,
        Instant uploadTimestamp,
        long duration,
        String status
) {}

