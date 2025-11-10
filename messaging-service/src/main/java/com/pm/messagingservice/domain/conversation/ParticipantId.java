package com.pm.messagingservice.domain.conversation;

import java.util.Objects;

/**
 * Value Object representing a participant ID
 */
public class ParticipantId {
    private final String value;

    private ParticipantId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Participant ID cannot be null or empty");
        }
        this.value = value;
    }

    public static ParticipantId of(String value) {
        return new ParticipantId(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParticipantId that = (ParticipantId) o;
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

