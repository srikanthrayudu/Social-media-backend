package com.example.socialgraphservice.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing a User's unique identity in the social graph domain.
 *
 * DDD PRINCIPLE: Value Objects are immutable and defined by their attributes, not identity.
 * Two UserIds with the same value are considered equal.
 *
 * This class is FRAMEWORK-AGNOSTIC - no Spring, JPA, or infrastructure concerns.
 */
public final class UserId {

    private final String value;

    private UserId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("UserId cannot be null or empty");
        }
        this.value = value;
    }

    /**
     * Factory method to create a UserId from a string value
     */
    public static UserId of(String value) {
        return new UserId(value);
    }

    /**
     * Factory method to generate a new unique UserId
     */
    public static UserId generate() {
        return new UserId(UUID.randomUUID().toString());
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserId userId = (UserId) o;
        return Objects.equals(value, userId.value);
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

