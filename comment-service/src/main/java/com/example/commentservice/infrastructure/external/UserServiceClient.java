package com.example.commentservice.infrastructure.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

/**
 * Client for communicating with the User Service
 * Validates users and fetches user profiles
 */
@Component
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);

    private final RestTemplate restTemplate;
    private final String userServiceUrl;

    public UserServiceClient(
            RestTemplate restTemplate,
            @Value("${services.user-service.url:http://user-service:8081}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }

    /**
     * Check if a user exists
     * @param userId The user ID to check
     * @return true if user exists, false otherwise
     */
    public boolean userExists(String userId) {
        try {
            String url = userServiceUrl + "/internal/users/" + userId + "/exists";
            Boolean exists = restTemplate.getForObject(url, Boolean.class);
            log.debug("✅ User {} exists: {}", userId, exists);
            return Boolean.TRUE.equals(exists);
        } catch (RestClientException e) {
            log.warn("⚠️ Failed to check if user {} exists: {}", userId, e.getMessage());
            return false; // Assume user doesn't exist if service unavailable
        }
    }

    /**
     * Get user profile information
     * @param userId The user ID
     * @return Optional containing user profile if found
     */
    public Optional<UserProfileDTO> getUserProfile(String userId) {
        try {
            String url = userServiceUrl + "/internal/users/" + userId;
            UserProfileDTO profile = restTemplate.getForObject(url, UserProfileDTO.class);

            if (profile != null) {
                log.debug("✅ Fetched profile for user {}: {}", userId, profile.getUsername());
                return Optional.of(profile);
            }

            log.warn("⚠️ User profile not found for userId: {}", userId);
            return Optional.empty();

        } catch (RestClientException e) {
            log.warn("⚠️ Failed to fetch user profile for {}: {}", userId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Get user profile with fallback
     * Returns a minimal profile with just the ID if service unavailable
     */
    public UserProfileDTO getUserProfileOrDefault(String userId) {
        return getUserProfile(userId)
                .orElseGet(() -> {
                    log.info("📋 Using default profile for user {}", userId);
                    return new UserProfileDTO(userId, "user_" + userId, "Unknown User", null);
                });
    }
}

