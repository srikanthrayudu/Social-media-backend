package com.pm.userservice.application.dto;

import java.time.Instant;
import java.util.List;

/**
 * Public profile response - shows limited information (no sensitive data)
 * Returned when viewing other users' profiles
 * Excludes: email, phoneNumber, dateOfBirth
 */
public record PublicProfileResponse(
        Long id,
        String username,
        String name,
        String displayName,
        String avatarUrl,
        String bio,
        String pronouns,
        String websiteLink,
        String gender,
        List<String> storyHighlights,
        Long postsCount,
        Long reelsCount,
        Long followersCount,
        Long followingCount,
        Instant createdAt,
        Instant updatedAt
) {
}

