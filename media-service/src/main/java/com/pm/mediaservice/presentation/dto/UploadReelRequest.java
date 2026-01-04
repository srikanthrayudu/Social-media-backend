package com.pm.mediaservice.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Request DTO for uploading a reel with metadata.
 *
 * <p>This is an immutable Java record used as the external HTTP contract.
 * The actual video file is handled separately via multipart form data.</p>
 *
 * <p>Validation is handled via Jakarta Validation annotations only - no Jackson annotations.</p>
 *
 * @param title        Reel title (required, max 500 chars)
 * @param description  Reel description (optional, max 5000 chars)
 * @param hashtags     List of hashtags without # prefix (optional)
 * @param tags         List of user tags (optional)
 * @param categoryBoxes List of category box identifiers (optional)
 * @param language     ISO 639-1 language code (optional, e.g., "en", "es")
 * @param visibility   Visibility level: PUBLIC, PRIVATE, FOLLOWERS_ONLY (defaults to PUBLIC)
 * @param location     Location string (optional)
 */
public record UploadReelRequest(
    @NotBlank(message = "Title is required")
    @Size(max = 500, message = "Title must not exceed 500 characters")
    String title,

    @Nullable
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    String description,

    @Nullable
    List<@Size(max = 100, message = "Hashtag must not exceed 100 characters") String> hashtags,

    @Nullable
    List<String> tags,

    @Nullable
    List<String> categoryBoxes,

    @Nullable
    @Size(max = 10, message = "Language code must not exceed 10 characters")
    String language,

    @Nullable
    String visibility,

    @Nullable
    @Size(max = 500, message = "Location must not exceed 500 characters")
    String location
) {
    /**
     * Compact constructor for validation and defaults.
     */
    public UploadReelRequest {
        // Default visibility to PUBLIC if not specified
        if (visibility == null || visibility.isBlank()) {
            visibility = "PUBLIC";
        }
        // Normalize visibility to uppercase
        visibility = visibility.toUpperCase();
    }
}

