package com.example.commentservice.application.dto;

import java.time.Instant;
import java.util.List;

/**
 * Data Transfer Object representing a comment in API responses.
 *
 * This DTO decouples the domain model from API representation,
 * allowing independent evolution of both.
 */
public record CommentResponse(
        String id,
        String postId,
        String authorId,
        String content,
        String parentCommentId,
        Instant createdAt,
        Instant updatedAt,
        boolean deleted,
        int replyCount,
        List<CommentResponse> replies
) {}
