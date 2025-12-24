package com.pm.messagingservice.infrastructure.external;

import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Client for communicating with the User Service.
 * Uses Spring HTTP Interface (UserServiceHttpClient) instead of direct RestClient calls.
 */
@Component
@Observed(name = "messaging.user.service.client")
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);

    private final UserServiceHttpClient httpClient;

    public UserServiceClient(UserServiceHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    /**
     * Get user by ID with basic profile info
     */
    public Optional<UserDTO> getUser(String userId) {
        try {
            UserDTO user = httpClient.getUser(userId);
            log.debug("✅ Fetched user: {}", userId);
            return Optional.ofNullable(user);
        } catch (Exception e) {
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
            Boolean exists = httpClient.userExists(userId);
            if (exists != null) {
                return exists;
            }
        } catch (Exception e) {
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
            String ids = String.join(",", userIds);
            List<UserDTO> users = httpClient.getUsersBatch(ids);

            if (users != null) {
                return users.stream()
                        .collect(Collectors.toMap(UserDTO::id, user -> user));
            }
        } catch (Exception e) {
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
            List<UserDTO> users = httpClient.searchUsers(query, limit);
            return users != null ? users : Collections.emptyList();
        } catch (Exception e) {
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
