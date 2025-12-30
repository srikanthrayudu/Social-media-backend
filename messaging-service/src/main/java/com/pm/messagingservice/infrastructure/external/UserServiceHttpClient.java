package com.pm.messagingservice.infrastructure.external;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

/**
 * Declarative HTTP client for user-service using Spring's @HttpExchange.
 * Modern replacement for direct RestClient calls.
 */
@HttpExchange
public interface UserServiceHttpClient {

    /**
     * Get user by ID.
     */
    @GetExchange("/users/{userId}")
    UserDTO getUser(@PathVariable("userId") String userId);

    /**
     * Check if user exists (lightweight).
     */
    @GetExchange("/users/{userId}/exists")
    Boolean userExists(@PathVariable("userId") String userId);

    /**
     * Get multiple users in batch.
     */
    @GetExchange("/users/batch")
    List<UserDTO> getUsersBatch(@RequestParam("ids") String ids);

    /**
     * Search users by query.
     */
    @GetExchange("/users/search")
    List<UserDTO> searchUsers(@RequestParam("q") String query, @RequestParam("limit") int limit);

    /**
     * Get block status between two users.
     */
    @GetExchange("/api/v1/users/{userId}/relationships/blocks/{targetUserId}/status")
    UserServiceClient.BlockStatusResponse getBlockStatus(
            @PathVariable("userId") String userId,
            @PathVariable("targetUserId") String targetUserId);
}

