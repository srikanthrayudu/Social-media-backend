package com.pm.userservice.application.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Private profile response - shows full information including sensitive data
 * Only returned when user views their own profile
 */
public record PrivateProfileResponse(
        Long id,
        String username,
        String name,
        String email,
        String displayName,
        String avatarUrl,
        String bio,
        String pronouns,
        String websiteLink,
        String gender,
        String phoneNumber,
        LocalDate dateOfBirth,
        List<String> storyHighlights,
        Long postsCount,
        Long reelsCount,
        Long followersCount,
        Long followingCount,
        Instant createdAt,
        Instant updatedAt
) {
}

