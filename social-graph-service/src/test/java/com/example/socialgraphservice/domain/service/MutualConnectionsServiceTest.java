package com.example.socialgraphservice.domain.service;

import com.example.socialgraphservice.domain.model.RelationshipType;
import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.infrastructure.persistence.InMemorySocialGraphRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MutualConnectionsService
 *
 * Tests graph algorithms and domain service logic.
 * Pure unit tests - no Spring context required.
 *
 * Optimized for Java 25 / Spring Boot 4 / Spring 7
 */
@Tag("unit")
@DisplayName("Mutual Connections Service Tests")
class MutualConnectionsServiceTest {

    private InMemorySocialGraphRepository graphRepository;
    private MutualConnectionsService service;

    @BeforeEach
    void setUp() {
        graphRepository = new InMemorySocialGraphRepository();
        service = new MutualConnectionsService(graphRepository);
    }

    @Test
    @DisplayName("Should find mutual follows between two users")
    void shouldFindMutualFollows() {
        UserId userA = UserId.of("A");
        UserId userB = UserId.of("B");
        UserId userC = UserId.of("C");
        UserId userD = UserId.of("D");

        // A follows C and D
        graphRepository.addEdge(userA, userC, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userA, userD, RelationshipType.FOLLOWS);

        // B follows C and D
        graphRepository.addEdge(userB, userC, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userB, userD, RelationshipType.FOLLOWS);

        Set<UserId> mutualFollows = service.findMutualFollows(userA, userB);

        assertEquals(2, mutualFollows.size());
        assertTrue(mutualFollows.contains(userC));
        assertTrue(mutualFollows.contains(userD));
    }

    @Test
    void shouldFindCommonFollowers() {
        UserId userA = UserId.of("A");
        UserId userB = UserId.of("B");
        UserId follower1 = UserId.of("F1");
        UserId follower2 = UserId.of("F2");

        // F1 and F2 follow both A and B
        graphRepository.addEdge(follower1, userA, RelationshipType.FOLLOWS);
        graphRepository.addEdge(follower1, userB, RelationshipType.FOLLOWS);
        graphRepository.addEdge(follower2, userA, RelationshipType.FOLLOWS);
        graphRepository.addEdge(follower2, userB, RelationshipType.FOLLOWS);

        Set<UserId> commonFollowers = service.findCommonFollowers(userA, userB);

        assertEquals(2, commonFollowers.size());
        assertTrue(commonFollowers.contains(follower1));
        assertTrue(commonFollowers.contains(follower2));
    }

    @Test
    void shouldDetectMutualFollowers() {
        UserId userA = UserId.of("A");
        UserId userB = UserId.of("B");

        // A follows B
        graphRepository.addEdge(userA, userB, RelationshipType.FOLLOWS);
        assertFalse(service.areMutualFollowers(userA, userB));

        // B follows A - now mutual
        graphRepository.addEdge(userB, userA, RelationshipType.FOLLOWS);
        assertTrue(service.areMutualFollowers(userA, userB));
    }

    @Test
    void shouldCalculateDegreeOfSeparation() {
        // Create a chain: A -> B -> C -> D
        UserId userA = UserId.of("A");
        UserId userB = UserId.of("B");
        UserId userC = UserId.of("C");
        UserId userD = UserId.of("D");

        graphRepository.addEdge(userA, userB, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userB, userC, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userC, userD, RelationshipType.FOLLOWS);

        assertEquals(0, service.calculateDegreeOfSeparation(userA, userA, 6));
        assertEquals(1, service.calculateDegreeOfSeparation(userA, userB, 6));
        assertEquals(2, service.calculateDegreeOfSeparation(userA, userC, 6));
        assertEquals(3, service.calculateDegreeOfSeparation(userA, userD, 6));
    }

    @Test
    void shouldReturnNegativeOneForUnconnectedUsers() {
        UserId userA = UserId.of("A");
        UserId userB = UserId.of("B");

        int degree = service.calculateDegreeOfSeparation(userA, userB, 6);
        assertEquals(-1, degree);
    }

    @Test
    void shouldSuggestConnectionsBasedOnMutualFollows() {
        // A follows B and C
        // B follows D and E
        // C follows D and F
        // Expected suggestions for A: D (2 connections), E (1), F (1)

        UserId userA = UserId.of("A");
        UserId userB = UserId.of("B");
        UserId userC = UserId.of("C");
        UserId userD = UserId.of("D");
        UserId userE = UserId.of("E");
        UserId userF = UserId.of("F");

        graphRepository.addEdge(userA, userB, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userA, userC, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userB, userD, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userB, userE, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userC, userD, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userC, userF, RelationshipType.FOLLOWS);

        List<UserId> suggestions = service.suggestConnections(userA, 10);

        assertFalse(suggestions.isEmpty());
        assertEquals(userD, suggestions.get(0)); // D should be first (most common)
        assertTrue(suggestions.contains(userE));
        assertTrue(suggestions.contains(userF));
    }

    @Test
    void shouldNotSuggestBlockedUsers() {
        UserId userA = UserId.of("A");
        UserId userB = UserId.of("B");
        UserId userC = UserId.of("C");

        graphRepository.addEdge(userA, userB, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userB, userC, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userA, userC, RelationshipType.BLOCKS); // A blocks C

        List<UserId> suggestions = service.suggestConnections(userA, 10);

        assertFalse(suggestions.contains(userC));
    }

    @Test
    void shouldNotSuggestAlreadyFollowedUsers() {
        UserId userA = UserId.of("A");
        UserId userB = UserId.of("B");
        UserId userC = UserId.of("C");

        graphRepository.addEdge(userA, userB, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userA, userC, RelationshipType.FOLLOWS);
        graphRepository.addEdge(userB, userC, RelationshipType.FOLLOWS);

        List<UserId> suggestions = service.suggestConnections(userA, 10);

        assertFalse(suggestions.contains(userB));
        assertFalse(suggestions.contains(userC));
    }
}

