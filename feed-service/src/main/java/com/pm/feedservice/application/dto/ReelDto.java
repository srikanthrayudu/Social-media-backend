package com.pm.feedservice.application.dto;

/**
 * API-facing immutable DTO representing a reel item in the feed.
 * Uses Java record for concise, immutable data representation.
 */
public record ReelDto(
        String id,
        String title,
        String description,
        String creatorId,
        long views,
        long likes,
        long watchTime,
        long shares,
        String category,
        double score,
        String mediaUrl,
        String thumbnailUrl
) {}

