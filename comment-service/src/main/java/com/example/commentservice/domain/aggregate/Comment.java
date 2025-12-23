package com.example.commentservice.domain.aggregate;

import com.example.commentservice.domain.valueobject.*;

import java.util.*;

/**
 * Aggregate Root: Comment
 *
 * DDD Principles Applied:
 * - This is the ONLY entry point for modifications to the Comment aggregate
 * - All business rules and invariants are enforced here
 * - Framework-agnostic (no Spring annotations)
 * - Encapsulates domain logic, not data
 *
 * Domain Rules Enforced:
 * 1. A comment must belong to exactly one post
 * 2. Replies must reference a valid parent comment
 * 3. Content must satisfy domain constraints (via Content value object)
 * 4. Deleted comments are soft-deleted (become placeholders)
 * 5. Cannot reply to a deleted comment
 * 6. Cannot modify a deleted comment
 */
public class Comment {

    private final CommentId id;
    private final PostId postId;
    private final UserId authorId;
    private Content content;
    private final CommentId parentCommentId; // null for top-level comments
    private final Timestamp createdAt;
    private Timestamp updatedAt;
    private boolean deleted;

    // Thread management - children are NOT part of the aggregate
    // They are managed separately for performance and scalability
    private final Set<CommentId> childCommentIds;

    /**
     * Private constructor - use factory methods to create instances.
     * Ensures all invariants are satisfied at construction.
     */
    private Comment(
            CommentId id,
            PostId postId,
            UserId authorId,
            Content content,
            CommentId parentCommentId,
            Timestamp createdAt
    ) {
        this.id = Objects.requireNonNull(id, "CommentId cannot be null");
        this.postId = Objects.requireNonNull(postId, "PostId cannot be null");
        this.authorId = Objects.requireNonNull(authorId, "UserId cannot be null");
        this.content = Objects.requireNonNull(content, "Content cannot be null");
        this.parentCommentId = parentCommentId; // can be null for top-level
        this.createdAt = Objects.requireNonNull(createdAt, "CreatedAt timestamp cannot be null");
        this.updatedAt = createdAt;
        this.deleted = false;
        this.childCommentIds = new HashSet<>();
    }

    /**
     * Factory method: Create a new top-level comment on a post.
     *
     * @param postId The post this comment belongs to
     * @param authorId The user creating the comment
     * @param content The comment text
     * @return A new Comment aggregate
     */
    public static Comment createTopLevelComment(PostId postId, UserId authorId, Content content) {
        return new Comment(
                CommentId.generate(),
                postId,
                authorId,
                content,
                null, // no parent for top-level comments
                Timestamp.now()
        );
    }

    /**
     * Factory method: Create a reply to an existing comment.
     *
     * Domain Rule: Replies must reference a parent comment.
     *
     * @param postId The post this comment belongs to
     * @param authorId The user creating the reply
     * @param content The reply text
     * @param parentCommentId The parent comment being replied to
     * @return A new Comment aggregate representing a reply
     */
    public static Comment createReply(
            PostId postId,
            UserId authorId,
            Content content,
            CommentId parentCommentId
    ) {
        if (parentCommentId == null) {
            throw new IllegalArgumentException("Parent comment ID cannot be null for replies");
        }

        return new Comment(
                CommentId.generate(),
                postId,
                authorId,
                content,
                parentCommentId,
                Timestamp.now()
        );
    }

    /**
     * Reconstitution constructor for loading from persistence.
     * Used by repositories to rebuild the aggregate from stored data.
     */
    public static Comment reconstitute(
            CommentId id,
            PostId postId,
            UserId authorId,
            Content content,
            CommentId parentCommentId,
            Timestamp createdAt,
            Timestamp updatedAt,
            boolean deleted,
            Set<CommentId> childCommentIds
    ) {
        Comment comment = new Comment(id, postId, authorId, content, parentCommentId, createdAt);
        comment.updatedAt = updatedAt;
        comment.deleted = deleted;
        if (childCommentIds != null) {
            comment.childCommentIds.addAll(childCommentIds);
        }
        return comment;
    }

    /**
     * Domain behavior: Update comment content.
     *
     * Business Rule: Cannot modify deleted comments.
     */
    public void updateContent(Content newContent) {
        if (deleted) {
            throw new IllegalStateException("Cannot update content of a deleted comment");
        }

        this.content = Objects.requireNonNull(newContent, "Content cannot be null");
        this.updatedAt = Timestamp.now();
    }

    /**
     * Domain behavior: Soft delete the comment.
     *
     * Business Rule: Deleted comments remain as placeholders to maintain thread structure.
     * The content is replaced with a placeholder message.
     */
    public void delete() {
        if (deleted) {
            throw new IllegalStateException("Comment is already deleted");
        }

        this.deleted = true;
        this.content = Content.of("[This comment has been deleted]");
        this.updatedAt = Timestamp.now();
    }

    /**
     * Domain behavior: Register that a child comment was added.
     *
     * Note: This doesn't create the child, it just tracks the relationship.
     */
    public void addChildComment(CommentId childId) {
        if (deleted) {
            throw new IllegalStateException("Cannot reply to a deleted comment");
        }

        this.childCommentIds.add(Objects.requireNonNull(childId, "Child comment ID cannot be null"));
    }

    /**
     * Domain query: Check if this is a top-level comment.
     */
    public boolean isTopLevel() {
        return parentCommentId == null;
    }

    /**
     * Domain query: Check if this is a reply.
     */
    public boolean isReply() {
        return parentCommentId != null;
    }

    /**
     * Domain query: Check if this comment is deleted.
     */
    public boolean isDeleted() {
        return deleted;
    }

    /**
     * Domain query: Get the number of direct replies.
     */
    public int getReplyCount() {
        return childCommentIds.size();
    }

    /**
     * Domain query: Check if this comment has replies.
     */
    public boolean hasReplies() {
        return !childCommentIds.isEmpty();
    }

    // Getters - expose value objects, not primitives where possible

    public CommentId getId() {
        return id;
    }

    public PostId getPostId() {
        return postId;
    }

    public UserId getAuthorId() {
        return authorId;
    }

    public Content getContent() {
        return content;
    }

    public CommentId getParentCommentId() {
        return parentCommentId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Returns an immutable view of child comment IDs.
     */
    public Set<CommentId> getChildCommentIds() {
        return Collections.unmodifiableSet(childCommentIds);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Comment comment = (Comment) o;
        return Objects.equals(id, comment.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + id +
                ", postId=" + postId +
                ", authorId=" + authorId +
                ", deleted=" + deleted +
                ", isTopLevel=" + isTopLevel() +
                ", replyCount=" + getReplyCount() +
                '}';
    }
}

