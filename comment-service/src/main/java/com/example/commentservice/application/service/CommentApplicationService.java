package com.example.commentservice.application.service;

import com.example.commentservice.application.dto.*;
import com.example.commentservice.application.mapper.CommentMapper;
import com.example.commentservice.domain.aggregate.Comment;
import com.example.commentservice.domain.repository.CommentRepository;
import com.example.commentservice.domain.service.KeywordDetectionService;
import com.example.commentservice.domain.valueobject.*;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Application Service: Orchestrates use cases for Comment operations
 *
 * Application Layer:
 * - Coordinates domain objects and services to fulfill use cases
 * - Does NOT contain business logic (that's in the domain layer)
 * - Handles transaction boundaries (if using real DB)
 * - Transforms between DTOs and domain objects
 *
 * DDD Principle:
 * Application services are thin orchestration layers.
 * They delegate to domain objects for business logic.
 */
@Service
@Observed(name = "comment.application.service")
public class CommentApplicationService {

    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;
    private final KeywordDetectionService keywordDetectionService;

    public CommentApplicationService(
            CommentRepository commentRepository,
            CommentMapper commentMapper,
            KeywordDetectionService keywordDetectionService
    ) {
        this.commentRepository = commentRepository;
        this.commentMapper = commentMapper;
        this.keywordDetectionService = keywordDetectionService;
    }

    /**
     * Use Case: Add a new comment to a post
     *
     * Business Flow:
     * 1. Validate input (basic null checks)
     * 2. Create domain objects from DTOs
     * 3. Check for prohibited keywords (domain service)
     * 4. Create Comment aggregate (domain logic)
     * 5. Persist via repository
     * 6. Return DTO response
     */
    public CommentResponse addComment(CreateCommentRequest request) {
        // Input validation
        validateCreateCommentRequest(request);

        // Transform to domain value objects
        PostId postId = PostId.of(request.postId());
        UserId authorId = UserId.of(request.authorId());
        Content content = Content.of(request.content());

        // Apply domain service: Check for prohibited keywords
        KeywordDetectionService.DetectionResult detection =
            keywordDetectionService.detectKeywords(content);

        if (detection.hasKeywords()) {
            throw new IllegalArgumentException(
                "Content contains prohibited keywords: " + detection.getUniqueKeywords()
            );
        }

        // Create domain aggregate (business logic in domain)
        Comment comment = Comment.createTopLevelComment(postId, authorId, content);

        // Persist
        Comment savedComment = commentRepository.save(comment);

        // Transform to DTO and return
        return commentMapper.toResponse(savedComment);
    }

    /**
     * Use Case: Reply to an existing comment
     *
     * Business Flow:
     * 1. Validate parent comment exists
     * 2. Check parent is not deleted
     * 3. Create reply Comment aggregate
     * 4. Update parent's child tracking
     * 5. Persist both
     * 6. Return DTO response
     */
    public CommentResponse replyToComment(CreateReplyRequest request) {
        // Input validation
        validateCreateReplyRequest(request);

        // Transform to domain value objects
        PostId postId = PostId.of(request.postId());
        CommentId parentCommentId = CommentId.of(request.parentCommentId());
        UserId authorId = UserId.of(request.authorId());
        Content content = Content.of(request.content());

        // Check for prohibited keywords
        KeywordDetectionService.DetectionResult detection =
            keywordDetectionService.detectKeywords(content);

        if (detection.hasKeywords()) {
            throw new IllegalArgumentException(
                "Content contains prohibited keywords: " + detection.getUniqueKeywords()
            );
        }

        // Verify parent comment exists and is not deleted
        Comment parentComment = commentRepository.findById(parentCommentId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Parent comment not found: " + parentCommentId
                ));

        if (parentComment.isDeleted()) {
            throw new IllegalStateException("Cannot reply to a deleted comment");
        }

        // Create reply aggregate (domain logic)
        Comment reply = Comment.createReply(postId, authorId, content, parentCommentId);

        // Update parent's child tracking (domain behavior)
        parentComment.addChildComment(reply.getId());

        // Persist both (in real DB, this would be a transaction)
        commentRepository.save(parentComment);
        Comment savedReply = commentRepository.save(reply);

        // Transform to DTO and return
        return commentMapper.toResponse(savedReply);
    }

    /**
     * Use Case: Update comment content
     */
    public CommentResponse updateComment(String commentId, UpdateCommentRequest request) {
        if (commentId == null || commentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment ID cannot be null or empty");
        }
        if (request == null || request.content() == null) {
            throw new IllegalArgumentException("Content cannot be null");
        }

        CommentId id = CommentId.of(commentId);
        Content newContent = Content.of(request.content());

        // Check for prohibited keywords
        KeywordDetectionService.DetectionResult detection =
            keywordDetectionService.detectKeywords(newContent);

        if (detection.hasKeywords()) {
            throw new IllegalArgumentException(
                "Content contains prohibited keywords: " + detection.getUniqueKeywords()
            );
        }

        // Retrieve aggregate
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Comment not found: " + commentId
                ));

        // Domain behavior
        comment.updateContent(newContent);

        // Persist
        Comment updatedComment = commentRepository.save(comment);

        return commentMapper.toResponse(updatedComment);
    }

    /**
     * Use Case: Delete a comment (soft delete)
     */
    public void deleteComment(String commentId) {
        if (commentId == null || commentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment ID cannot be null or empty");
        }

        CommentId id = CommentId.of(commentId);

        // Retrieve aggregate
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Comment not found: " + commentId
                ));

        // Domain behavior (soft delete)
        comment.delete();

        // Persist
        commentRepository.save(comment);
    }

    /**
     * Use Case: Get a single comment by ID
     */
    public CommentResponse getComment(String commentId) {
        if (commentId == null || commentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment ID cannot be null or empty");
        }

        CommentId id = CommentId.of(commentId);

        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Comment not found: " + commentId
                ));

        return commentMapper.toResponse(comment);
    }

    /**
     * Use Case: Get all top-level comments for a post
     */
    public List<CommentResponse> getPostComments(String postId) {
        if (postId == null || postId.trim().isEmpty()) {
            throw new IllegalArgumentException("Post ID cannot be null or empty");
        }

        PostId pid = PostId.of(postId);

        List<Comment> comments = commentRepository.findTopLevelCommentsByPostId(pid);

        return comments.stream()
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Use Case: Get comment thread (comment with all nested replies)
     */
    public CommentThreadResponse getCommentThread(String commentId) {
        if (commentId == null || commentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment ID cannot be null or empty");
        }

        CommentId id = CommentId.of(commentId);

        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Comment not found: " + commentId
                ));

        return buildThreadResponse(comment);
    }

    /**
     * Recursive method to build a complete thread with nested replies.
     */
    private CommentThreadResponse buildThreadResponse(Comment comment) {
        CommentResponse commentResponse = commentMapper.toResponse(comment);

        // Get all replies
        List<Comment> replies = commentRepository.findRepliesByParentId(comment.getId());

        // Recursively build reply threads
        List<CommentThreadResponse> replyThreads = replies.stream()
                .map(this::buildThreadResponse)
                .collect(Collectors.toList());

        return new CommentThreadResponse(commentResponse, replyThreads);
    }

    /**
     * Use Case: Get replies to a specific comment (flat list)
     */
    public List<CommentResponse> getCommentReplies(String commentId) {
        if (commentId == null || commentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment ID cannot be null or empty");
        }

        CommentId id = CommentId.of(commentId);

        // Verify comment exists
        if (!commentRepository.existsById(id)) {
            throw new IllegalArgumentException("Comment not found: " + commentId);
        }

        List<Comment> replies = commentRepository.findRepliesByParentId(id);

        return replies.stream()
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());
    }

    // Private validation methods

    private void validateCreateCommentRequest(CreateCommentRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        if (request.postId() == null || request.postId().trim().isEmpty()) {
            throw new IllegalArgumentException("Post ID cannot be null or empty");
        }
        if (request.authorId() == null || request.authorId().trim().isEmpty()) {
            throw new IllegalArgumentException("Author ID cannot be null or empty");
        }
        if (request.content() == null) {
            throw new IllegalArgumentException("Content cannot be null");
        }
    }

    private void validateCreateReplyRequest(CreateReplyRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        if (request.postId() == null || request.postId().trim().isEmpty()) {
            throw new IllegalArgumentException("Post ID cannot be null or empty");
        }
        if (request.parentCommentId() == null || request.parentCommentId().trim().isEmpty()) {
            throw new IllegalArgumentException("Parent comment ID cannot be null or empty");
        }
        if (request.authorId() == null || request.authorId().trim().isEmpty()) {
            throw new IllegalArgumentException("Author ID cannot be null or empty");
        }
        if (request.content() == null) {
            throw new IllegalArgumentException("Content cannot be null");
        }
    }
}

