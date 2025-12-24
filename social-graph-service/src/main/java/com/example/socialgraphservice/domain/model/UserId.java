package com.example.socialgraphservice.domain.model;

import java.util.UUID;

/**
 * Value Object representing a User's unique identity in the social graph
 * domain.
 *
 * DDD PRINCIPLE: Value Objects are immutable and defined by their attributes,
 * not identity.
 * Two UserIds with the same value are considered equal.
 *
 * This class is FRAMEWORK-AGNOSTIC - no Spring, JPA, or infrastructure
 * concerns.
 */
public record UserId(String value) {
    public UserId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("UserId cannot be null or empty");
        }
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

    @Override
    public String toString() {
        return value;
    }
}
