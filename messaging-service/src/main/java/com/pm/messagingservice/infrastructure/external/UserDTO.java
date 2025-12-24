package com.pm.messagingservice.infrastructure.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * User DTO from user-service
 * Used for user validation and profile enrichment
 * Modernized to Java 25 Record
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserDTO(
        String id,
        String username,
        String name,
        String email,
        String profilePictureUrl,
        String bio,
        boolean active) {
    // Canonical constructor handled by record

    // Compatible constructor for partial data
    public UserDTO(String id, String username, String name) {
        this(id, username, name, null, null, null, true);
    }
}
