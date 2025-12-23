package com.example.commentservice.presentation.controller;

import com.example.commentservice.application.dto.CommentResponse;
import com.example.commentservice.application.service.CommentApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Post-related comment queries.
 *
 * Separated from CommentController to follow Single Responsibility Principle
 * and provide clear API organization.
 */
@RestController
@RequestMapping("/api/v1/posts")
public class PostCommentController {

    private final CommentApplicationService commentApplicationService;

    public PostCommentController(CommentApplicationService commentApplicationService) {
        this.commentApplicationService = commentApplicationService;
    }

    /**
     * Get all top-level comments for a specific post.
     *
     * GET /api/v1/posts/{postId}/comments
     *
     * This returns only top-level comments (not replies).
     * To get full threads, use /api/v1/comments/{commentId}/thread for each comment.
     */
    @GetMapping("/{postId}/comments")
    public ResponseEntity<List<CommentResponse>> getPostComments(
            @PathVariable String postId
    ) {
        List<CommentResponse> comments = commentApplicationService.getPostComments(postId);
        return ResponseEntity.ok(comments);
    }
}

