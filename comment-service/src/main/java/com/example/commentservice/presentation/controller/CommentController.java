package com.example.commentservice.presentation.controller;

import com.example.commentservice.application.dto.*;
import com.example.commentservice.application.service.CommentApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Comment operations
 *
 * Presentation Layer:
 * - Thin controller - delegates all logic to application services
 * - Handles HTTP concerns (status codes, headers, etc.)
 * - No business logic or algorithms
 * - No validation logic (basic checks only)
 *
 * API Design:
 * - RESTful endpoints reflecting use cases, not CRUD
 * - Clear resource modeling
 * - Proper HTTP status codes
 */
@RestController
@RequestMapping("/api/v1/comments")
public class CommentController {

    private final CommentApplicationService commentApplicationService;

    public CommentController(CommentApplicationService commentApplicationService) {
        this.commentApplicationService = commentApplicationService;
    }

    /**
     * Create a new top-level comment on a post.
     *
     * POST /api/v1/comments
     */
    @PostMapping
    public ResponseEntity<CommentResponse> createComment(
            @RequestBody CreateCommentRequest request
    ) {
        CommentResponse response = commentApplicationService.addComment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Create a reply to an existing comment.
     *
     * POST /api/v1/comments/replies
     */
    @PostMapping("/replies")
    public ResponseEntity<CommentResponse> createReply(
            @RequestBody CreateReplyRequest request
    ) {
        CommentResponse response = commentApplicationService.replyToComment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get a specific comment by ID.
     *
     * GET /api/v1/comments/{commentId}
     */
    @GetMapping("/{commentId}")
    public ResponseEntity<CommentResponse> getComment(
            @PathVariable String commentId
    ) {
        CommentResponse response = commentApplicationService.getComment(commentId);
        return ResponseEntity.ok(response);
    }

    /**
     * Update comment content.
     *
     * PUT /api/v1/comments/{commentId}
     */
    @PutMapping("/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable String commentId,
            @RequestBody UpdateCommentRequest request
    ) {
        CommentResponse response = commentApplicationService.updateComment(commentId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a comment (soft delete).
     *
     * DELETE /api/v1/comments/{commentId}
     */
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable String commentId
    ) {
        commentApplicationService.deleteComment(commentId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get all replies to a specific comment.
     *
     * GET /api/v1/comments/{commentId}/replies
     */
    @GetMapping("/{commentId}/replies")
    public ResponseEntity<List<CommentResponse>> getCommentReplies(
            @PathVariable String commentId
    ) {
        List<CommentResponse> replies = commentApplicationService.getCommentReplies(commentId);
        return ResponseEntity.ok(replies);
    }

    /**
     * Get complete comment thread (comment with nested replies).
     *
     * GET /api/v1/comments/{commentId}/thread
     */
    @GetMapping("/{commentId}/thread")
    public ResponseEntity<CommentThreadResponse> getCommentThread(
            @PathVariable String commentId
    ) {
        CommentThreadResponse thread = commentApplicationService.getCommentThread(commentId);
        return ResponseEntity.ok(thread);
    }
}

