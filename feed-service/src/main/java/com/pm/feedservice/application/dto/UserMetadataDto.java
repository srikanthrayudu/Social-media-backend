package com.pm.feedservice.application.dto;

import java.util.Map;

/**
 * DTO for user metadata fetched from user-service.
 * Contains user ID and category weights for personalized feed generation.
 */
public record UserMetadataDto(
        Long userId,
        Map<String, Double> categoryWeights) {
    /**
     * Get weight for a specific category, defaults to equal weight if not found.
     */
    public double getWeightForCategory(String category) {
        if (categoryWeights == null || category == null) {
            return 1.0 / 15.0; // Default equal weight for 15 categories
        }
        return categoryWeights.getOrDefault(category, 1.0 / 15.0);
    }

    // Getters for compatibility
    public Long getUserId() {
        return userId();
    }

    public Map<String, Double> getCategoryWeights() {
        return categoryWeights();
    }
}
