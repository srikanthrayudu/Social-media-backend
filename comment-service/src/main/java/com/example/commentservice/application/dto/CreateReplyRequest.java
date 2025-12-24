package com.example.commentservice.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for creating a reply to an existing comment.
 */
public record CreateReplyRequest(
        @NotBlank(message = "Post ID is required") String postId,
        @NotBlank(message = "Parent comment ID is required") String parentCommentId,
        @NotBlank(message = "Author ID is required") String authorId,
        @NotBlank(message = "Content is required") @Size(max = 5000, message = "Content must not exceed 5000 characters") String content
) {}
