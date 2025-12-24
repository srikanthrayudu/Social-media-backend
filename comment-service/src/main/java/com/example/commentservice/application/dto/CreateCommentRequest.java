package com.example.commentservice.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for creating a new top-level comment.
 *
 * Application Layer:
 * - Used to decouple API contracts from domain model
 * - Validation happens at the presentation layer
 * - Converted to domain objects by application services
 */
public record CreateCommentRequest(
        @NotBlank(message = "Post ID is required") String postId,
        @NotBlank(message = "Author ID is required") String authorId,
        @NotBlank(message = "Content is required") @Size(max = 5000, message = "Content must not exceed 5000 characters") String content
) {}
