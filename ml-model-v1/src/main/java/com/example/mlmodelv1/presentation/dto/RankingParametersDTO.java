package com.example.mlmodelv1.presentation.dto;

import jakarta.validation.constraints.Min;

/**
 * API DTO for ranking parameters.
 */
public record RankingParametersDTO(
        @Min(value = 0, message = "Views weight cannot be negative")
        double wViews,

        @Min(value = 0, message = "Likes weight cannot be negative")
        double wLikes,

        @Min(value = 0, message = "Watch time weight cannot be negative")
        double wWatchTime,

        @Min(value = 0, message = "Shares weight cannot be negative")
        double wShares
) {
}
