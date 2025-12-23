package com.example.socialgraphservice.domain.model;

/**
 * Value Object representing the type of relationship between users in the social graph.
 *
 * DDD PRINCIPLE: Enumeration as a Value Object to enforce valid relationship types.
 *
 * DOMAIN RULES encoded here:
 * - FOLLOWS: User A follows User B (directional)
 * - BLOCKS: User A blocks User B (prevents following, messaging)
 * - TRUSTS: User A trusts User B (higher confidence connection)
 *
 * This is a PURE DOMAIN concept with no infrastructure dependencies.
 */
public enum RelationshipType {

    /**
     * Represents a follow relationship - User A is interested in User B's content
     */
    FOLLOWS("follows"),

    /**
     * Represents a block relationship - User A has blocked User B
     * DOMAIN RULE: Blocking prevents following and other interactions
     */
    BLOCKS("blocks"),

    /**
     * Represents a trust relationship - User A trusts User B
     * DOMAIN RULE: Trust implies a stronger connection than following
     */
    TRUSTS("trusts");

    private final String label;

    RelationshipType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Domain logic: Check if this relationship type prevents another
     * Example: BLOCKS prevents FOLLOWS
     */
    public boolean prevents(RelationshipType other) {
        if (this == BLOCKS) {
            return other == FOLLOWS || other == TRUSTS;
        }
        return false;
    }
}

