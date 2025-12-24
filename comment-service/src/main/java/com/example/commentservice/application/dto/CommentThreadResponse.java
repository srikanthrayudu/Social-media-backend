package com.example.commentservice.application.dto;

import java.util.List;

/**
 * Data Transfer Object representing a complete comment thread.
 * Contains a comment and all its nested replies.
 */
public record CommentThreadResponse(
        CommentResponse comment,
        List<CommentThreadResponse> replies
) {}
