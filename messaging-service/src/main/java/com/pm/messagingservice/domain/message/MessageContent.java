package com.pm.messagingservice.domain.message;

import java.util.Objects;

/**
 * Value Object representing message content
 */
public class MessageContent {
    private final String value;

    private MessageContent(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be null or empty");
        }
        if (value.length() > 5000) {
            throw new IllegalArgumentException("Message content cannot exceed 5000 characters");
        }
        this.value = value;
    }

    public static MessageContent of(String value) {
        return new MessageContent(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MessageContent that = (MessageContent) o;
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

