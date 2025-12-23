package com.example.commentservice.infrastructure.persistence;

import com.example.commentservice.domain.aggregate.Comment;
import com.example.commentservice.domain.repository.CommentRepository;
import com.example.commentservice.domain.valueobject.CommentId;
import com.example.commentservice.domain.valueobject.PostId;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-Memory Implementation of CommentRepository
 *
 * Infrastructure Layer:
 * - This is a TECHNICAL concern, not a domain concern
 * - Uses Spring's @Repository annotation (infrastructure layer can use framework)
 * - Thread-safe using ConcurrentHashMap
 * - Implements the domain's repository interface
 *
 * Future Migration Path:
 * To replace with PostgreSQL:
 * 1. Create a new implementation using Spring Data JPA
 * 2. Map Comment aggregate to JPA entities
 * 3. Change the @Primary annotation or configuration
 * 4. No domain layer changes required
 *
 * To replace with Event Sourcing:
 * 1. Create an event store implementation
 * 2. Store domain events instead of current state
 * 3. Rebuild aggregates from events
 * 4. No domain layer changes required
 */
@Repository
public class InMemoryCommentRepository implements CommentRepository {

    // Thread-safe storage
    private final Map<CommentId, Comment> commentStore = new ConcurrentHashMap<>();

    @Override
    public Comment save(Comment comment) {
        if (comment == null) {
            throw new IllegalArgumentException("Comment cannot be null");
        }

        commentStore.put(comment.getId(), comment);
        return comment;
    }

    @Override
    public Optional<Comment> findById(CommentId commentId) {
        if (commentId == null) {
            throw new IllegalArgumentException("CommentId cannot be null");
        }

        return Optional.ofNullable(commentStore.get(commentId));
    }

    @Override
    public List<Comment> findTopLevelCommentsByPostId(PostId postId) {
        if (postId == null) {
            throw new IllegalArgumentException("PostId cannot be null");
        }

        return commentStore.values().stream()
                .filter(comment -> comment.getPostId().equals(postId))
                .filter(Comment::isTopLevel)
                .sorted((c1, c2) -> c2.getCreatedAt().getValue()
                        .compareTo(c1.getCreatedAt().getValue())) // Newest first
                .collect(Collectors.toList());
    }

    @Override
    public List<Comment> findRepliesByParentId(CommentId parentCommentId) {
        if (parentCommentId == null) {
            throw new IllegalArgumentException("Parent CommentId cannot be null");
        }

        return commentStore.values().stream()
                .filter(comment -> parentCommentId.equals(comment.getParentCommentId()))
                .sorted(Comparator.comparing(comment ->
                        comment.getCreatedAt().getValue())) // Oldest first for replies
                .collect(Collectors.toList());
    }

    @Override
    public List<Comment> findAllByPostId(PostId postId) {
        if (postId == null) {
            throw new IllegalArgumentException("PostId cannot be null");
        }

        return commentStore.values().stream()
                .filter(comment -> comment.getPostId().equals(postId))
                .sorted(Comparator.comparing(comment ->
                        comment.getCreatedAt().getValue()))
                .collect(Collectors.toList());
    }

    @Override
    public long countByPostId(PostId postId) {
        if (postId == null) {
            throw new IllegalArgumentException("PostId cannot be null");
        }

        return commentStore.values().stream()
                .filter(comment -> comment.getPostId().equals(postId))
                .count();
    }

    @Override
    public void deleteById(CommentId commentId) {
        if (commentId == null) {
            throw new IllegalArgumentException("CommentId cannot be null");
        }

        commentStore.remove(commentId);
    }

    @Override
    public boolean existsById(CommentId commentId) {
        if (commentId == null) {
            throw new IllegalArgumentException("CommentId cannot be null");
        }

        return commentStore.containsKey(commentId);
    }

    /**
     * Utility method for testing and demos - clear all data.
     * NOT part of the repository interface.
     */
    public void clearAll() {
        commentStore.clear();
    }

    /**
     * Utility method for testing and demos - get total comment count.
     * NOT part of the repository interface.
     */
    public long getTotalCount() {
        return commentStore.size();
    }
}

