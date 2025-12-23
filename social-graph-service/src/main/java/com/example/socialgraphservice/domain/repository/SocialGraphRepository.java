package com.example.socialgraphservice.domain.repository;

import com.example.socialgraphservice.domain.model.RelationshipType;
import com.example.socialgraphservice.domain.model.UserId;

import java.util.Set;

/**
 * Repository interface for the Social Graph abstraction.
 *
 * DDD PRINCIPLES:
 * - This is a DOMAIN-LEVEL ABSTRACTION of a graph structure
 * - Defined in terms of domain concepts, not infrastructure
 * - Implementation details are hidden in infrastructure layer
 *
 * GRAPH ABSTRACTION:
 * This interface represents the social graph as a directed, labeled graph where:
 * - Nodes are users (UserId)
 * - Edges are relationships (RelationshipType)
 * - The graph supports efficient traversal and querying
 *
 * FUTURE-PROOFING:
 * Current implementation: In-memory adjacency lists (HashMap<UserId, Set<Edge>>)
 * Future implementation: Can be replaced with:
 *   - JanusGraph (distributed, ACID)
 *   - ArangoDB (multi-model)
 *   - TinkerPop-compatible graph DB
 *
 * The interface is intentionally simple to support various backends.
 * Complex traversals (shortest path, PageRank) would use domain services
 * that delegate to this abstraction.
 */
public interface SocialGraphRepository {

    /**
     * Add an edge (relationship) to the graph
     *
     * @param sourceUserId The source node
     * @param targetUserId The target node
     * @param type The edge label (relationship type)
     */
    void addEdge(UserId sourceUserId, UserId targetUserId, RelationshipType type);

    /**
     * Remove an edge from the graph
     *
     * @param sourceUserId The source node
     * @param targetUserId The target node
     * @param type The edge label to remove
     */
    void removeEdge(UserId sourceUserId, UserId targetUserId, RelationshipType type);

    /**
     * Check if an edge exists
     *
     * @param sourceUserId The source node
     * @param targetUserId The target node
     * @param type The edge label to check
     * @return true if edge exists
     */
    boolean hasEdge(UserId sourceUserId, UserId targetUserId, RelationshipType type);

    /**
     * Get all outgoing neighbors of a user for a specific relationship type
     *
     * @param userId The source node
     * @param type The relationship type to query
     * @return Set of target user IDs
     */
    Set<UserId> getOutgoingNeighbors(UserId userId, RelationshipType type);

    /**
     * Get all incoming neighbors (who has this relationship TO the user)
     *
     * @param userId The target node
     * @param type The relationship type to query
     * @return Set of source user IDs
     */
    Set<UserId> getIncomingNeighbors(UserId userId, RelationshipType type);

    /**
     * Get all outgoing neighbors regardless of relationship type
     *
     * @param userId The source node
     * @return Set of target user IDs
     */
    Set<UserId> getAllOutgoingNeighbors(UserId userId);

    /**
     * Get all incoming neighbors regardless of relationship type
     *
     * @param userId The target node
     * @return Set of source user IDs
     */
    Set<UserId> getAllIncomingNeighbors(UserId userId);

    /**
     * Remove all edges related to a user (for deletion)
     *
     * @param userId The user node to remove
     */
    void removeAllEdges(UserId userId);
}

