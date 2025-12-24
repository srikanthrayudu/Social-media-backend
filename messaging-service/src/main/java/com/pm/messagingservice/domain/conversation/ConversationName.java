package com.pm.messagingservice.domain.conversation;

/**
 * Value Object representing a conversation name
 */
public record ConversationName(String value) {
    public ConversationName {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Conversation name cannot be null or empty");
        }
        if (value.length() > 100) {
            throw new IllegalArgumentException("Conversation name cannot exceed 100 characters");
        }
    }

    public static ConversationName of(String value) {
        return new ConversationName(value);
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
