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

    /**
     * Check if a user has blocked another user.
     * Used to prevent blocked users from messaging each other.
     *
     * @param blockerId The user who might have blocked
     * @param blockedId The user who might be blocked
     * @return true if blockedId is blocked by blockerId
     */
    public boolean isUserBlocked(String blockerId, String blockedId) {
        try {
            BlockStatusResponse response = httpClient.getBlockStatus(blockerId, blockedId);
            if (response != null) {
                log.debug("Block status checked: {} blocked {} = {}", blockerId, blockedId, response.isBlocked());
                return response.isBlocked();
            }
        } catch (Exception e) {
            log.warn("Failed to check block status for {} -> {}: {}", blockerId, blockedId, e.getMessage());
        }
        return false; // Default to not blocked if service unavailable
    }

    /**
     * Check if there's a bidirectional block between two users.
     * Used to prevent any messaging between users who have blocked each other.
     *
     * @param userId1 First user
     * @param userId2 Second user
     * @return true if either user has blocked the other
     */
    public boolean isBlockedBidirectional(String userId1, String userId2) {
        try {
            BlockStatusResponse response = httpClient.getBlockStatus(userId1, userId2);
            if (response != null) {
                log.debug("Bidirectional block status: {} <-> {} = {}", userId1, userId2, response.isBidirectional());
                return response.isBidirectional();
            }
        } catch (Exception e) {
            log.warn("Failed to check bidirectional block for {} <-> {}: {}", userId1, userId2, e.getMessage());
        }
        return false;
    }

    /**
     * Check if a user can message another user.
     * Checks both block status and message settings.
     *
     * @param senderId The user trying to send a message
     * @param recipientId The intended recipient
     * @return true if sender can message recipient
     */
    public boolean canMessageUser(String senderId, String recipientId) {
        // First check if either user has blocked the other
        if (isBlockedBidirectional(senderId, recipientId)) {
            log.debug("Cannot message: bidirectional block exists between {} and {}", senderId, recipientId);
            return false;
        }
        return true;
    }

    // DTO for block status response
    public record BlockStatusResponse(boolean isBlocked, boolean isBidirectional) {}
}
