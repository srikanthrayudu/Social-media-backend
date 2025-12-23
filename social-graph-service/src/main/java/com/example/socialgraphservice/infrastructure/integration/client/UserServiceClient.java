package com.example.socialgraphservice.infrastructure.integration.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Client for User Service Integration
 *
 * INFRASTRUCTURE LAYER:
 * - Handles HTTP communication with User Service
 * - Validates user existence
 * - Fetches user profiles
 */
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);

    private final RestClient restClient;

    public UserServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Check if a user exists in User Service
     */
    public boolean userExists(String userId) {
        try {
            restClient.get()
                .uri("/api/v1/users/{userId}", userId)
                .retrieve()
                .toBodilessEntity();
            return true;
        } catch (Exception e) {
            log.warn("User {} not found in User Service: {}", userId, e.getMessage());
            return false;
        }
    }

    /**
     * Get user profile information
     */
    public Map<String, Object> getUserProfile(String userId) {
        try {
            return restClient.get()
                .uri("/api/v1/users/{userId}", userId)
                .retrieve()
                .body(Map.class);
        } catch (Exception e) {
            log.error("Failed to fetch user profile for {}: {}", userId, e.getMessage());
            return null;
        }
    }

    /**
     * Validate multiple users exist
     */
    public boolean validateUsers(String... userIds) {
        for (String userId : userIds) {
            if (!userExists(userId)) {
                return false;
            }
        }
        return true;
    }
}

