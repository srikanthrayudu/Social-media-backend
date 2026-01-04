package com.pm.mediaservice.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Request DTO for creating a text post.
 *
 * <p>This is an immutable Java record used as the external HTTP contract.
 * Validation is handled via Jakarta Validation annotations only - no Jackson annotations.</p>
 *
 * <p>Field naming follows camelCase convention which matches the Jackson configuration,
 * eliminating the need for @JsonProperty annotations.</p>
 *
 * @param title      Post title (required, max 500 chars)
 * @param content    Post content/body text (optional, max 10000 chars)
 * @param hashtags   List of hashtags without # prefix (optional)
 * @param tags       List of user tags (optional)
 * @param categories List of category identifiers (optional)
 * @param language   ISO 639-1 language code (optional, e.g., "en", "es")
 * @param visibility Visibility level: PUBLIC, PRIVATE, FOLLOWERS_ONLY (defaults to PUBLIC)
 * @param location   Location string (optional)
 */
public record CreatePostRequest(
    @NotBlank(message = "Title is required")
    @Size(max = 500, message = "Title must not exceed 500 characters")
    String title,

    @Nullable
    @Size(max = 10000, message = "Content must not exceed 10000 characters")
    String content,

    @Nullable
    List<@Size(max = 100, message = "Hashtag must not exceed 100 characters") String> hashtags,

    @Nullable
    List<String> tags,

    @Nullable
    List<String> categories,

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
    public CreatePostRequest {
        // Default visibility to PUBLIC if not specified
        if (visibility == null || visibility.isBlank()) {
            visibility = "PUBLIC";
        }
        // Normalize visibility to uppercase
        visibility = visibility.toUpperCase();
    }
}

