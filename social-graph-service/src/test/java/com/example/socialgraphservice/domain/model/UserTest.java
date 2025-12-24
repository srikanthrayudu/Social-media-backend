package com.example.socialgraphservice.domain.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for User aggregate root
 *
 * Tests business rules and domain invariants
 */
class UserTest {

    @Test
    void shouldCreateUserWithValidId() {
        UserId userId = UserId.of("user-123");
        User user = User.create(userId);

        assertNotNull(user);
        assertEquals(userId, user.userId());
        assertTrue(user.getOutgoingRelationships().isEmpty());
    }

    @Test
    void shouldNotCreateUserWithNullId() {
        assertThrows(IllegalArgumentException.class, () -> User.create(null));
    }

    @Test
    void shouldAddFollowRelationship() {
        User user = User.create(UserId.of("user-1"));
        UserId targetId = UserId.of("user-2");

        user.addRelationship(targetId, RelationshipType.FOLLOWS);

        assertTrue(user.hasRelationship(targetId, RelationshipType.FOLLOWS));
        assertEquals(1, user.getFollowing().size());
        assertTrue(user.getFollowing().contains(targetId));
    }

    @Test
    void shouldNotAllowSelfRelationship() {
        UserId userId = UserId.of("user-1");
        User user = User.create(userId);

        assertThrows(IllegalArgumentException.class,
                () -> user.addRelationship(userId, RelationshipType.FOLLOWS));
    }

    @Test
    void shouldNotAllowFollowingBlockedUser() {
        User user = User.create(UserId.of("user-1"));
        UserId targetId = UserId.of("user-2");

        // Block user first
        user.addRelationship(targetId, RelationshipType.BLOCKS);

        // Try to follow - should fail
        assertThrows(IllegalStateException.class,
                () -> user.addRelationship(targetId, RelationshipType.FOLLOWS));
    }

    @Test
    void shouldBlockUserAndRemoveFollowRelationship() {
        User user = User.create(UserId.of("user-1"));
        UserId targetId = UserId.of("user-2");

        // Follow first
        user.addRelationship(targetId, RelationshipType.FOLLOWS);
        assertTrue(user.hasRelationship(targetId, RelationshipType.FOLLOWS));

        // Block - should remove follow
        user.block(targetId);

        assertFalse(user.hasRelationship(targetId, RelationshipType.FOLLOWS));
        assertTrue(user.hasRelationship(targetId, RelationshipType.BLOCKS));
    }

    @Test
    void shouldHandleDuplicateRelationshipsIdempotently() {
        User user = User.create(UserId.of("user-1"));
        UserId targetId = UserId.of("user-2");

        user.addRelationship(targetId, RelationshipType.FOLLOWS);
        user.addRelationship(targetId, RelationshipType.FOLLOWS); // Duplicate

        assertEquals(1, user.getFollowing().size());
    }

    @Test
    void shouldRemoveRelationship() {
        User user = User.create(UserId.of("user-1"));
        UserId targetId = UserId.of("user-2");

        user.addRelationship(targetId, RelationshipType.FOLLOWS);
        assertTrue(user.hasRelationship(targetId, RelationshipType.FOLLOWS));

        user.removeRelationship(targetId, RelationshipType.FOLLOWS);
        assertFalse(user.hasRelationship(targetId, RelationshipType.FOLLOWS));
    }

    @Test
    void shouldGetFollowingSet() {
        User user = User.create(UserId.of("user-1"));
        UserId user2 = UserId.of("user-2");
        UserId user3 = UserId.of("user-3");

        user.addRelationship(user2, RelationshipType.FOLLOWS);
        user.addRelationship(user3, RelationshipType.FOLLOWS);

        assertEquals(2, user.getFollowing().size());
        assertTrue(user.getFollowing().contains(user2));
        assertTrue(user.getFollowing().contains(user3));
    }

    @Test
    void shouldGetBlockedSet() {
        User user = User.create(UserId.of("user-1"));
        UserId user2 = UserId.of("user-2");

        user.block(user2);

        assertEquals(1, user.getBlocked().size());
        assertTrue(user.getBlocked().contains(user2));
    }

    @Test
    void shouldUnblockUser() {
        User user = User.create(UserId.of("user-1"));
        UserId targetId = UserId.of("user-2");

        user.block(targetId);
        assertTrue(user.hasRelationship(targetId, RelationshipType.BLOCKS));

        user.unblock(targetId);
        assertFalse(user.hasRelationship(targetId, RelationshipType.BLOCKS));
    }
}
