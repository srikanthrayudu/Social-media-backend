package com.example.commentservice.domain.valueobject;

import java.util.Objects;

/**
 * Value Object representing the status of a comment.
 *
 * DDD Principle:
 * - Encapsulates the state transition rules for comments
 * - Makes the comment lifecycle explicit in the domain model
 * - Type-safe alternative to boolean flags or string constants
 *
 * Status Transitions:
 * ACTIVE → EDITED → ACTIVE (after edit)
 * ACTIVE → FLAGGED (by moderation)
 * ACTIVE → DELETED (soft delete)
 * FLAGGED → ACTIVE (after review)
 * FLAGGED → DELETED (after review)
 *
 * DELETED is a terminal state (cannot transition out)
 */
public final class CommentStatus {

    /**
     * The comment is active and visible to all users.
     */
    public static final CommentStatus ACTIVE = new CommentStatus("ACTIVE");

    /**
     * The comment has been edited by the author.
     * This is informational and doesn't prevent visibility.
     */
    public static final CommentStatus EDITED = new CommentStatus("EDITED");

    /**
     * The comment has been flagged for moderation review.
     * It may be hidden from public view depending on moderation policy.
     */
    public static final CommentStatus FLAGGED = new CommentStatus("FLAGGED");

    /**
     * The comment has been deleted (soft delete).
     * Content is replaced with a placeholder.
     */
    public static final CommentStatus DELETED = new CommentStatus("DELETED");

    private final String value;

    private CommentStatus(String value) {
        this.value = value;
    }

    /**
     * Factory method to create status from string value.
     * Used for deserialization and persistence.
     */
    public static CommentStatus of(String value) {
        if (value == null) {
            throw new IllegalArgumentException("CommentStatus value cannot be null");
        }

        return switch (value.toUpperCase()) {
            case "ACTIVE" -> ACTIVE;
            case "EDITED" -> EDITED;
            case "FLAGGED" -> FLAGGED;
            case "DELETED" -> DELETED;
            default -> throw new IllegalArgumentException("Unknown CommentStatus: " + value);
        };
    }

    /**
     * Domain rule: Check if comment is visible to users.
     */
    public boolean isVisible() {
        return this == ACTIVE || this == EDITED;
    }

    /**
     * Domain rule: Check if comment can be edited.
     */
    public boolean canBeEdited() {
        return this == ACTIVE || this == EDITED || this == FLAGGED;
    }

    /**
     * Domain rule: Check if comment can be deleted.
     */
    public boolean canBeDeleted() {
        return this != DELETED;
    }

    /**
     * Domain rule: Check if comment is in terminal state.
     */
    public boolean isTerminal() {
        return this == DELETED;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CommentStatus that = (CommentStatus) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}

