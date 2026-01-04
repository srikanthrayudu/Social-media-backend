package com.pm.messagingservice.infrastructure.external;

/**
 * User DTO from user-service.
 * Used for user validation and profile enrichment.
 *
 * Note: Unknown properties are ignored via Jackson configuration
 * (DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES = false)
 * rather than using @JsonIgnoreProperties annotation.
 * This approach is AOT/native-image friendly.
 */
public record UserDTO(
        String id,
        String username,
        String name,
        String email,
        String profilePictureUrl,
        String bio,
        boolean active) {

    /**
     * Compatible constructor for partial data.
     */
    public UserDTO(String id, String username, String name) {
        this(id, username, name, null, null, null, true);
    }
}
