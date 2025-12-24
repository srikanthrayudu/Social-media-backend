package com.example.socialgraphservice.presentation.dto;

/**
 * Request DTO for follow/unfollow operations
 *
 * PRESENTATION LAYER:
 * - Simple data transfer object
 * - No business logic
 * - Used for API request deserialization
 */
public record FollowRequest(String followerId, String followeeId) {
}
