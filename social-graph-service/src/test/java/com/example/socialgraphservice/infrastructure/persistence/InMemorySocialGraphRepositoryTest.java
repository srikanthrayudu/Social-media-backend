package com.example.socialgraphservice.infrastructure.persistence;

import com.example.socialgraphservice.domain.model.RelationshipType;
import com.example.socialgraphservice.domain.model.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InMemorySocialGraphRepository
 *
 * Tests infrastructure implementation details.
 * Pure unit tests - no Spring context required.
 *
 * Optimized for Java 25 / Spring Boot 4 / Spring 7
 */
@Tag("unit")
@DisplayName("In-Memory Social Graph Repository Tests")
class InMemorySocialGraphRepositoryTest {

    private InMemorySocialGraphRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemorySocialGraphRepository();
    }

    @Test
    @DisplayName("Should add edge between two users")
    void shouldAddEdge() {
        UserId source = UserId.of("user-1");
        UserId target = UserId.of("user-2");

        repository.addEdge(source, target, RelationshipType.FOLLOWS);

        assertTrue(repository.hasEdge(source, target, RelationshipType.FOLLOWS));
    }

    @Test
    void shouldRemoveEdge() {
        UserId source = UserId.of("user-1");
        UserId target = UserId.of("user-2");

        repository.addEdge(source, target, RelationshipType.FOLLOWS);
        assertTrue(repository.hasEdge(source, target, RelationshipType.FOLLOWS));

        repository.removeEdge(source, target, RelationshipType.FOLLOWS);
        assertFalse(repository.hasEdge(source, target, RelationshipType.FOLLOWS));
    }

    @Test
    void shouldGetOutgoingNeighbors() {
        UserId source = UserId.of("user-1");
        UserId target1 = UserId.of("user-2");
        UserId target2 = UserId.of("user-3");

        repository.addEdge(source, target1, RelationshipType.FOLLOWS);
        repository.addEdge(source, target2, RelationshipType.FOLLOWS);

        Set<UserId> neighbors = repository.getOutgoingNeighbors(source, RelationshipType.FOLLOWS);

        assertEquals(2, neighbors.size());
        assertTrue(neighbors.contains(target1));
        assertTrue(neighbors.contains(target2));
    }

    @Test
    void shouldGetIncomingNeighbors() {
        UserId target = UserId.of("user-1");
        UserId source1 = UserId.of("user-2");
        UserId source2 = UserId.of("user-3");

        repository.addEdge(source1, target, RelationshipType.FOLLOWS);
        repository.addEdge(source2, target, RelationshipType.FOLLOWS);

        Set<UserId> neighbors = repository.getIncomingNeighbors(target, RelationshipType.FOLLOWS);

        assertEquals(2, neighbors.size());
        assertTrue(neighbors.contains(source1));
        assertTrue(neighbors.contains(source2));
    }

    @Test
    void shouldHandleDifferentRelationshipTypes() {
        UserId source = UserId.of("user-1");
        UserId target = UserId.of("user-2");

        repository.addEdge(source, target, RelationshipType.FOLLOWS);
        repository.addEdge(source, target, RelationshipType.TRUSTS);

        assertTrue(repository.hasEdge(source, target, RelationshipType.FOLLOWS));
        assertTrue(repository.hasEdge(source, target, RelationshipType.TRUSTS));
        assertFalse(repository.hasEdge(source, target, RelationshipType.BLOCKS));
    }

    @Test
    void shouldRemoveAllEdgesForUser() {
        UserId user = UserId.of("user-1");
        UserId user2 = UserId.of("user-2");
        UserId user3 = UserId.of("user-3");

        // Add outgoing edges
        repository.addEdge(user, user2, RelationshipType.FOLLOWS);
        repository.addEdge(user, user3, RelationshipType.FOLLOWS);

        // Add incoming edges
        repository.addEdge(user2, user, RelationshipType.FOLLOWS);
        repository.addEdge(user3, user, RelationshipType.FOLLOWS);

        repository.removeAllEdges(user);

        // Verify all edges removed
        assertFalse(repository.hasEdge(user, user2, RelationshipType.FOLLOWS));
        assertFalse(repository.hasEdge(user, user3, RelationshipType.FOLLOWS));
        assertFalse(repository.hasEdge(user2, user, RelationshipType.FOLLOWS));
        assertFalse(repository.hasEdge(user3, user, RelationshipType.FOLLOWS));
    }

    @Test
    void shouldReturnEmptySetForNonExistentUser() {
        UserId user = UserId.of("non-existent");

        Set<UserId> neighbors = repository.getOutgoingNeighbors(user, RelationshipType.FOLLOWS);
        assertTrue(neighbors.isEmpty());
    }

    @Test
    void shouldMaintainBidirectionalIndex() {
        UserId source = UserId.of("user-1");
        UserId target = UserId.of("user-2");

        repository.addEdge(source, target, RelationshipType.FOLLOWS);

        // Check outgoing
        Set<UserId> outgoing = repository.getOutgoingNeighbors(source, RelationshipType.FOLLOWS);
        assertTrue(outgoing.contains(target));

        // Check incoming
        Set<UserId> incoming = repository.getIncomingNeighbors(target, RelationshipType.FOLLOWS);
        assertTrue(incoming.contains(source));
    }
}

