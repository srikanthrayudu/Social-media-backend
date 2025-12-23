package com.example.commentservice.domain.valueobject;

import java.util.Objects;

/**
 * Value Object representing comment content with business invariants.
 *
 * DDD Principle: Encapsulates business rules related to content validation.
 * Domain rules are enforced at construction time, ensuring invariants are never violated.
 */
public final class Content {

    private static final int MIN_LENGTH = 1;
    private static final int MAX_LENGTH = 5000;

    private final String text;

    private Content(String text) {
        validate(text);
        this.text = text.trim();
    }

    /**
     * Factory method to create content from text.
     *
     * @throws IllegalArgumentException if content violates business rules
     */
    public static Content of(String text) {
        return new Content(text);
    }

    /**
     * Domain invariant: Content must meet length requirements.
     */
    private void validate(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Content cannot be null");
        }

        String trimmed = text.trim();

        if (trimmed.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(
                "Content must be at least " + MIN_LENGTH + " character(s)"
            );
        }

        if (trimmed.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                "Content cannot exceed " + MAX_LENGTH + " characters"
            );
        }
    }

    public String getText() {
        return text;
    }

    /**
     * Returns the content length.
     */
    public int length() {
        return text.length();
    }

    /**
     * Domain behavior: Check if content is empty or whitespace-only.
     */
    public boolean isEmpty() {
        return text.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Content content = (Content) o;
        return Objects.equals(text, content.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text);
    }

    @Override
    public String toString() {
        return text;
    }
}

