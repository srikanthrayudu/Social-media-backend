package com.pm.messagingservice.domain.conversation;

import java.util.Objects;

/**
 * Value Object representing a conversation name
 */
public class ConversationName {
    private final String value;

    private ConversationName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Conversation name cannot be null or empty");
        }
        if (value.length() > 100) {
            throw new IllegalArgumentException("Conversation name cannot exceed 100 characters");
        }
        this.value = value;
    }

    public static ConversationName of(String value) {
        return new ConversationName(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ConversationName that = (ConversationName) o;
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

