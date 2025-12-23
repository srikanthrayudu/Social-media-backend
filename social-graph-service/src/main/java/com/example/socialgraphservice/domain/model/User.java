package com.example.socialgraphservice.domain.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Aggregate Root representing a User in the social graph domain.
 *
 * DDD PRINCIPLES:
 * - This is an ENTITY (has identity) and the AGGREGATE ROOT
 * - Encapsulates business rules and domain invariants
 * - Controls access to internal state
 * - All modifications go through domain methods
 *
 * DOMAIN RESPONSIBILITIES:
 * - Manage outgoing relationships (who this user follows, blocks, trusts)
 * - Enforce relationship rules (cannot follow blocked users, etc.)
 * - Maintain consistency of the user's social connections
 *
 * NOTE: This is FRAMEWORK-AGNOSTIC - no JPA, Spring, or database annotations.
 * Pure domain logic only.
 */
public class User {

    private final UserId userId;
    private final Set<Relationship> outgoingRelationships;

    /**
     * Private constructor - use factory methods
     */
    private User(UserId userId, Set<Relationship> outgoingRelationships) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        this.userId = userId;
        this.outgoingRelationships = new HashSet<>(outgoingRelationships);
    }

    /**
     * Factory method to create a new user
     */
    public static User create(UserId userId) {
        return new User(userId, new HashSet<>());
    }

    /**
     * Factory method to reconstitute a user from storage
     */
    public static User reconstitute(UserId userId, Set<Relationship> relationships) {
        return new User(userId, relationships);
    }

    public UserId getUserId() {
        return userId;
    }

    /**
     * Returns an immutable view of outgoing relationships
     */
    public Set<Relationship> getOutgoingRelationships() {
        return Collections.unmodifiableSet(outgoingRelationships);
    }

    /**
     * DOMAIN METHOD: Add a relationship from this user to another
     *
     * BUSINESS RULES ENFORCED:
     * 1. Cannot create relationship to self
     * 2. Cannot follow a blocked user
     * 3. Cannot trust a blocked user
     * 4. Duplicate relationships are not allowed
     */
    public void addRelationship(UserId targetUserId, RelationshipType type) {
        // Rule 1: Cannot relate to self
        if (this.userId.equals(targetUserId)) {
            throw new IllegalArgumentException("Cannot create a relationship with yourself");
        }

        // Create the new relationship
        Relationship newRelationship = Relationship.create(this.userId, targetUserId, type);

        // Rule 2 & 3: Check for conflicting relationships
        for (Relationship existing : outgoingRelationships) {
            if (existing.getTargetUserId().equals(targetUserId)) {
                if (existing.conflictsWith(newRelationship)) {
                    throw new IllegalStateException(
                        String.format("Cannot %s user %s because of existing %s relationship",
                            type.getLabel(), targetUserId, existing.getType().getLabel())
                    );
                }
                // Rule 4: Duplicate check
                if (existing.getType() == type) {
                    // Relationship already exists - idempotent operation
                    return;
                }
            }
        }

        outgoingRelationships.add(newRelationship);
    }

    /**
     * DOMAIN METHOD: Remove a relationship
     */
    public void removeRelationship(UserId targetUserId, RelationshipType type) {
        outgoingRelationships.removeIf(r ->
            r.getTargetUserId().equals(targetUserId) && r.getType() == type
        );
    }

    /**
     * DOMAIN QUERY: Check if this user has a specific relationship to another user
     */
    public boolean hasRelationship(UserId targetUserId, RelationshipType type) {
        return outgoingRelationships.stream()
            .anyMatch(r -> r.getTargetUserId().equals(targetUserId) && r.getType() == type);
    }

    /**
     * DOMAIN QUERY: Get all users this user follows
     */
    public Set<UserId> getFollowing() {
        return getRelationshipTargets(RelationshipType.FOLLOWS);
    }

    /**
     * DOMAIN QUERY: Get all users this user blocks
     */
    public Set<UserId> getBlocked() {
        return getRelationshipTargets(RelationshipType.BLOCKS);
    }

    /**
     * DOMAIN QUERY: Get all users this user trusts
     */
    public Set<UserId> getTrusted() {
        return getRelationshipTargets(RelationshipType.TRUSTS);
    }

    /**
     * Helper method to get targets of a specific relationship type
     */
    private Set<UserId> getRelationshipTargets(RelationshipType type) {
        return outgoingRelationships.stream()
            .filter(r -> r.getType() == type)
            .map(Relationship::getTargetUserId)
            .collect(Collectors.toSet());
    }

    /**
     * DOMAIN METHOD: Block a user (removes follow/trust if exists, adds block)
     */
    public void block(UserId targetUserId) {
        // Remove any existing follow or trust relationships
        removeRelationship(targetUserId, RelationshipType.FOLLOWS);
        removeRelationship(targetUserId, RelationshipType.TRUSTS);

        // Add block relationship
        addRelationship(targetUserId, RelationshipType.BLOCKS);
    }

    /**
     * DOMAIN METHOD: Unblock a user
     */
    public void unblock(UserId targetUserId) {
        removeRelationship(targetUserId, RelationshipType.BLOCKS);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        // Entity equality based on ID only
        return Objects.equals(userId, user.userId);
    }

    @Override
    public int hashCode() {
        // Entity hash based on ID only
        return Objects.hash(userId);
    }

    @Override
    public String toString() {
        return String.format("User[id=%s, relationships=%d]",
            userId, outgoingRelationships.size());
    }
}

