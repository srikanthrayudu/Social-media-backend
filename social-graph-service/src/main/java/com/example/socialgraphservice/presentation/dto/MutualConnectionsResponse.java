package com.example.socialgraphservice.presentation.dto;

import java.util.Set;

/**
 * Response DTO for mutual connections query
 */
public record MutualConnectionsResponse(
        String userAId,
        String userBId,
        Set<String> mutualFollows,
        Set<String> commonFollowers,
        boolean areMutualFollowers,
        int mutualFollowsCount) {
}
