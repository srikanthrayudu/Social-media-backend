package com.example.socialgraphservice.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Value Object representing a social connection/relationship between two users.
 *
 * DDD PRINCIPLE: This is an immutable Value Object representing a directed edge
 * in the social graph from one user to another.
 *
 * DOMAIN INVARIANTS:
 * - A relationship must have a source, target, and type
 * - Source and target must be different users
 * - Relationships are immutable once created
 *
 * NOTE: This is NOT an Entity - two relationships with the same attributes are equal.
 * The identity comes from the combination of source, target, and type.
 */
public final class Relationship {

    private final UserId sourceUserId;
    private final UserId targetUserId;
    private final RelationshipType type;
    private final Instant createdAt;

    private Relationship(UserId sourceUserId, UserId targetUserId, RelationshipType type, Instant createdAt) {
        // Validate domain invariants
        if (sourceUserId == null) {
            throw new IllegalArgumentException("Source user ID cannot be null");
        }
        if (targetUserId == null) {
            throw new IllegalArgumentException("Target user ID cannot be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("Relationship type cannot be null");
        }
        if (sourceUserId.equals(targetUserId)) {
            throw new IllegalArgumentException("A user cannot have a relationship with themselves");
        }

        this.sourceUserId = sourceUserId;
        this.targetUserId = targetUserId;
        this.type = type;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    /**
     * Factory method to create a new relationship
     */
    public static Relationship create(UserId sourceUserId, UserId targetUserId, RelationshipType type) {
        return new Relationship(sourceUserId, targetUserId, type, Instant.now());
    }

    /**
     * Factory method for reconstituting a relationship (e.g., from storage)
     */
    public static Relationship reconstitute(UserId sourceUserId, UserId targetUserId,
                                           RelationshipType type, Instant createdAt) {
        return new Relationship(sourceUserId, targetUserId, type, createdAt);
    }

    public UserId getSourceUserId() {
        return sourceUserId;
    }

    public UserId getTargetUserId() {
        return targetUserId;
    }

    public RelationshipType getType() {
        return type;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Domain logic: Check if this relationship is the reverse of another
     */
    public boolean isReverseOf(Relationship other) {
        return this.sourceUserId.equals(other.targetUserId)
            && this.targetUserId.equals(other.sourceUserId)
            && this.type == other.type;
    }

    /**
     * Domain logic: Check if this relationship conflicts with another
     * Example: Cannot follow someone you've blocked
     */
    public boolean conflictsWith(Relationship other) {
        // Same users, same direction
        if (!this.sourceUserId.equals(other.sourceUserId) ||
            !this.targetUserId.equals(other.targetUserId)) {
            return false;
        }

        return this.type.prevents(other.type) || other.type.prevents(this.type);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Relationship that = (Relationship) o;
        return Objects.equals(sourceUserId, that.sourceUserId) &&
               Objects.equals(targetUserId, that.targetUserId) &&
               type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sourceUserId, targetUserId, type);
    }

    @Override
    public String toString() {
        return String.format("%s -[%s]-> %s", sourceUserId, type.getLabel(), targetUserId);
    }
}

