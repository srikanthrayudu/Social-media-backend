package com.example.commentservice.domain.repository;

import com.example.commentservice.domain.aggregate.Comment;
import com.example.commentservice.domain.valueobject.CommentId;
import com.example.commentservice.domain.valueobject.PostId;

import java.util.List;
import java.util.Optional;

/**
 * Repository Interface for Comment Aggregate
 *
 * DDD Principles:
 * - This is a DOMAIN interface, part of the domain layer
 * - Defines operations in terms of domain concepts, not database operations
 * - Framework-agnostic (no Spring annotations)
 * - Implementation details are in the infrastructure layer
 *
 * Future-Proofing:
 * This interface can be implemented by:
 * - In-memory storage (current implementation)
 * - PostgreSQL with JPA
 * - Event-sourced storage
 * - Distributed databases (Cassandra, MongoDB, etc.)
 * - No domain changes required for migration
 */
public interface CommentRepository {

    /**
     * Save a comment aggregate (insert or update).
     *
     * @param comment The comment to save
     * @return The saved comment
     */
    Comment save(Comment comment);

    /**
     * Find a comment by its unique identifier.
     *
     * @param commentId The comment identifier
     * @return Optional containing the comment if found, empty otherwise
     */
    Optional<Comment> findById(CommentId commentId);

    /**
     * Find all top-level comments for a specific post.
     * Top-level comments are those without a parent comment.
     *
     * @param postId The post identifier
     * @return List of top-level comments, ordered by creation time (newest first)
     */
    List<Comment> findTopLevelCommentsByPostId(PostId postId);

    /**
     * Find all replies to a specific comment.
     *
     * @param parentCommentId The parent comment identifier
     * @return List of reply comments, ordered by creation time (oldest first)
     */
    List<Comment> findRepliesByParentId(CommentId parentCommentId);

    /**
     * Find all comments for a specific post (including replies).
     * Useful for bulk operations or analytics.
     *
     * @param postId The post identifier
     * @return List of all comments for the post
     */
    List<Comment> findAllByPostId(PostId postId);

    /**
     * Count total comments for a post.
     *
     * @param postId The post identifier
     * @return Total number of comments (including replies)
     */
    long countByPostId(PostId postId);

    /**
     * Delete a comment by ID.
     * Note: In practice, we use soft deletes (Comment.delete() method),
     * but this method supports hard deletion if needed.
     *
     * @param commentId The comment identifier
     */
    void deleteById(CommentId commentId);

    /**
     * Check if a comment exists.
     *
     * @param commentId The comment identifier
     * @return true if the comment exists, false otherwise
     */
    boolean existsById(CommentId commentId);
}

