package com.example.commentservice.domain.valueobject;

import java.util.Objects;

/**
 * Value Object representing a Post identifier from another bounded context.
 *
 * DDD Principle: PostId represents a reference to an aggregate in a different
 * bounded context (Post Service). We only store the identifier, not the full Post entity.
 */
public final class PostId {

    private final String value;

    private PostId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("PostId cannot be null or empty");
        }
        this.value = value;
    }

    public static PostId of(String value) {
        return new PostId(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PostId postId = (PostId) o;
        return Objects.equals(value, postId.value);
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

