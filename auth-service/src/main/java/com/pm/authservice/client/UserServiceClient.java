package com.pm.authservice.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Client for communicating with the User Service.
 * Handles user creation synchronization between Auth Service and User Service.
 */
@Component
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);

    private final RestTemplate restTemplate;
    private final String userServiceUrl;

    public UserServiceClient(
            RestTemplate restTemplate,
            @Value("${services.user-service.url:http://localhost:8081}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }

    /**
     * Creates a user in the User Service.
     * This is called during registration to ensure users exist in both services.
     *
     * @param authUserId The auth user ID (will be used as user ID in User Service)
     * @param username The username
     * @param email The email address
     * @param name The display name (defaults to username if not provided)
     * @return true if user was created successfully, false otherwise
     */
    public boolean createUser(Long authUserId, String username, String email, String name) {
        try {
            String displayName = (name != null && !name.isBlank()) ? name : username;

            Map<String, Object> userRequest = new HashMap<>();
            userRequest.put("id", authUserId);  // ⭐ Pass authUserId as user ID
            userRequest.put("username", username);
            userRequest.put("email", email);
            userRequest.put("name", displayName);
            userRequest.put("demoUser", false);

            // Use the internal sync endpoint for better control and logging
            String url = userServiceUrl + "/internal/sync-user";

            log.debug("📤 Syncing user to User Service: {} ({}) with ID: {}", username, email, authUserId);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    url,
                    userRequest,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.CREATED) {
                log.info("✅ Successfully synced user to User Service: {} ({}) with ID: {}",
                        username, email, authUserId);
                log.info("   → User profile, preferences, and settings initialized with defaults");
                return true;
            } else {
                log.warn("⚠️ Unexpected response from User Service: {}", response.getStatusCode());
                return false;
            }

        } catch (RestClientException e) {
            // Log but don't fail registration - user exists in Auth Service
            log.error("❌ Failed to sync user to User Service: {} ({}). Error: {}",
                    username, email, e.getMessage());
            log.error("   → Registration will continue, but user data may be incomplete.");
            log.error("   → Manual sync may be required for user ID: {}", authUserId);
            return false;
        }
    }

    /**
     * Checks if a user exists in the User Service.
     *
     * @param userId The user ID to check
     * @return true if user exists, false otherwise
     */
    public boolean userExists(Long userId) {
        try {
            String url = userServiceUrl + "/users/" + userId;
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (RestClientException e) {
            log.debug("User {} not found in User Service", userId);
            return false;
        }
    }
}

