package com.example.mlmodelv1.presentation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * API DTO for Reel data.
 */
public record ReelDTO(
        String id,

        @NotBlank(message = "Title is required")
        String title,

        String description,

        String creatorId,

        @Min(value = 0, message = "Views cannot be negative")
        int views,

        @Min(value = 0, message = "Likes cannot be negative")
        int likes,

        @Min(value = 0, message = "Watch time cannot be negative")
        double watchTime,

        @Min(value = 0, message = "Shares cannot be negative")
        int shares,

        @NotBlank(message = "Category is required")
        String category,

        double score,

        String mediaUrl,

        String thumbnailUrl
) {
}
