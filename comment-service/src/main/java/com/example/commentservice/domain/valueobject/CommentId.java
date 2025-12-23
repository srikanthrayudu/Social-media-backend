package com.example.commentservice.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing a unique comment identifier.
 *
 * DDD Principle: Value Objects are immutable and defined by their attributes.
 * This class is framework-agnostic and contains no Spring annotations.
 */
public final class CommentId {

    private final String value;

    private CommentId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("CommentId cannot be null or empty");
        }
        this.value = value;
    }

    /**
     * Factory method to create a new CommentId with a generated UUID.
     */
    public static CommentId generate() {
        return new CommentId(UUID.randomUUID().toString());
    }

    /**
     * Factory method to create a CommentId from an existing string.
     */
    public static CommentId of(String value) {
        return new CommentId(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CommentId commentId = (CommentId) o;
        return Objects.equals(value, commentId.value);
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

