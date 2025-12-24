package com.example.socialgraphservice.presentation.dto;

import java.util.List;
import java.util.Set;

/**
 * Response DTO for user connections
 *
 * PRESENTATION LAYER:
 * - Aggregates multiple domain queries into a single response
 * - Converts domain types (UserId) to primitive types (String)
 */
public record UserConnectionsResponse(
        String userId,
        Set<String> following,
        Set<String> followers,
        Set<String> blockedUsers,
        Set<String> trustedUsers,
        List<String> suggestedConnections) {
}
