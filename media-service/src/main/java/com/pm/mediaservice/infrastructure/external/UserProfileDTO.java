package com.pm.mediaservice.infrastructure.external;

/**
 * User Profile DTO from user-service.
 * Used for creator validation and enrichment.
 *
 * Note: Unknown properties are ignored via Jackson configuration
 * (DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES = false)
 * rather than using @JsonIgnoreProperties annotation.
 * This approach is AOT/native-image friendly.
 */
public record UserProfileDTO(
        String id,
        String username,
        String name,
        String profilePictureUrl,
        String bio,
        boolean verified,
        boolean active) {
}
