package com.example.commentservice.domain.valueobject;

import java.time.Instant;
import java.util.Objects;

/**
 * Value Object representing a timestamp with comparison capabilities.
 *
 * DDD Principle: Encapsulates temporal logic within the domain.
 */
public final class Timestamp {

    private final Instant value;

    private Timestamp(Instant value) {
        if (value == null) {
            throw new IllegalArgumentException("Timestamp cannot be null");
        }
        this.value = value;
    }

    /**
     * Creates a timestamp representing the current moment.
     */
    public static Timestamp now() {
        return new Timestamp(Instant.now());
    }

    /**
     * Creates a timestamp from an existing Instant.
     */
    public static Timestamp of(Instant instant) {
        return new Timestamp(instant);
    }

    /**
     * Creates a timestamp from epoch milliseconds.
     */
    public static Timestamp ofEpochMilli(long epochMilli) {
        return new Timestamp(Instant.ofEpochMilli(epochMilli));
    }

    public Instant getValue() {
        return value;
    }

    /**
     * Domain behavior: Check if this timestamp is before another.
     */
    public boolean isBefore(Timestamp other) {
        return this.value.isBefore(other.value);
    }

    /**
     * Domain behavior: Check if this timestamp is after another.
     */
    public boolean isAfter(Timestamp other) {
        return this.value.isAfter(other.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Timestamp timestamp = (Timestamp) o;
        return Objects.equals(value, timestamp.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}

