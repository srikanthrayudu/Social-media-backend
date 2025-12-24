package com.pm.messagingservice.domain.message;

/**
 * Value Object representing message content
 */
public record MessageContent(String value) {
    public MessageContent {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be null or empty");
        }
        if (value.length() > 5000) {
            throw new IllegalArgumentException("Message content cannot exceed 5000 characters");
        }
    }

    public static MessageContent of(String value) {
        return new MessageContent(value);
    }

    @Override
    public String toString() {
        return value;
    }

    // For compatibility with code using .getValue()
    public String getValue() {
        return value;
    }
}
