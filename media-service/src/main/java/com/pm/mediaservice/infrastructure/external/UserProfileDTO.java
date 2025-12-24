package com.pm.mediaservice.infrastructure.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * User Profile DTO from user-service
 * Used for creator validation and enrichment
 * Modernized to Java 25 Record
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserProfileDTO(
        String id,
        String username,
        String name,
        String profilePictureUrl,
        String bio,
        boolean verified,
        boolean active) {
    // Canonical constructor handled by record
}
