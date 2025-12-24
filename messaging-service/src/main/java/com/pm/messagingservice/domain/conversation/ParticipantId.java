package com.pm.messagingservice.domain.conversation;

/**
 * Value Object representing a participant ID
 */
public record ParticipantId(String value) {
    public ParticipantId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Participant ID cannot be null or empty");
        }
    }

    public static ParticipantId of(String value) {
        return new ParticipantId(value);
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
