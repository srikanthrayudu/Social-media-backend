package com.pm.messagingservice.infrastructure.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Client for communicating with the User Service
 * Handles user validation and profile fetching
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
     * Get user by ID with basic profile info
     */
    public Optional<UserDTO> getUser(String userId) {
        try {
            String url = userServiceUrl + "/users/" + userId;
            UserDTO user = restTemplate.getForObject(url, UserDTO.class);
            log.debug("✅ Fetched user: {}", userId);
            return Optional.ofNullable(user);
        } catch (RestClientException e) {
            log.warn("❌ User not found or service unavailable: {} - {}", userId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Check if user exists (lightweight)
     */
    public boolean userExists(String userId) {
        try {
            // Try the exists endpoint first (if available)
            String url = userServiceUrl + "/users/" + userId + "/exists";
            Boolean exists = restTemplate.getForObject(url, Boolean.class);
            if (exists != null) {
                return exists;
            }
        } catch (RestClientException e) {
            log.debug("Exists endpoint not available, falling back to full fetch");
        }

        // Fallback to full user fetch
        return getUser(userId).isPresent();
    }

    /**
     * Get multiple users in batch (for conversation participants)
     */
    public Map<String, UserDTO> getUsers(List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new HashMap<>();
        }

        // Try batch endpoint first
        try {
            String url = userServiceUrl + "/users/batch?ids=" + String.join(",", userIds);
            ResponseEntity<List<UserDTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<UserDTO>>() {}
            );

            if (response.getBody() != null) {
                return response.getBody().stream()
                        .collect(Collectors.toMap(UserDTO::getId, user -> user));
            }
        } catch (RestClientException e) {
            log.debug("Batch endpoint not available, fetching users individually");
        }

        // Fallback to individual fetches
        Map<String, UserDTO> users = new HashMap<>();
        for (String userId : userIds) {
            getUser(userId).ifPresent(user -> users.put(userId, user));
        }

        return users;
    }

    /**
     * Search users by username (for adding to conversations)
     */
    public List<UserDTO> searchUsers(String query, int limit) {
        try {
            String url = userServiceUrl + "/users/search?q=" + query + "&limit=" + limit;
            ResponseEntity<List<UserDTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<UserDTO>>() {}
            );

            return response.getBody() != null ? response.getBody() : Collections.emptyList();
        } catch (RestClientException e) {
            log.warn("Failed to search users: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Validate that all user IDs exist
     * Returns list of invalid user IDs
     */
    public List<String> validateUsers(List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, UserDTO> existingUsers = getUsers(userIds);

        return userIds.stream()
                .filter(id -> !existingUsers.containsKey(id))
                .collect(Collectors.toList());
    }
}

