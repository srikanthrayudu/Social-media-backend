package com.example.socialgraphservice.infrastructure.persistence;

import com.example.socialgraphservice.domain.model.RelationshipType;
import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.domain.repository.SocialGraphRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of the Social Graph repository using adjacency lists.
 *
 * IMPLEMENTATION STRATEGY:
 * - Uses ConcurrentHashMap for thread-safe operations
 * - Adjacency list representation: Map<SourceUserId, Map<RelationshipType, Set<TargetUserId>>>
 * - Maintains both outgoing and incoming edges for efficient bidirectional queries
 *
 * DATA STRUCTURES:
 * - outgoingEdges: SourceUser -> RelationType -> Set<TargetUser>
 * - incomingEdges: TargetUser -> RelationType -> Set<SourceUser>
 *
 * FUTURE MIGRATION PATH:
 * This implementation can be replaced with:
 * 1. JanusGraph: Replace maps with Gremlin traversals
 *    - addEdge() -> g.V(source).addE(type).to(V(target))
 *    - getOutgoingNeighbors() -> g.V(source).out(type)
 *
 * 2. ArangoDB: Replace with AQL queries
 *    - addEdge() -> INSERT edge document into edge collection
 *    - getOutgoingNeighbors() -> FOR edge IN edges FILTER edge._from == source
 *
 * The domain layer remains unchanged during migration.
 */
public class InMemorySocialGraphRepository implements SocialGraphRepository {

    // Outgoing edges: source -> type -> targets
    private final Map<UserId, Map<RelationshipType, Set<UserId>>> outgoingEdges;

    // Incoming edges: target -> type -> sources (reverse index for efficient queries)
    private final Map<UserId, Map<RelationshipType, Set<UserId>>> incomingEdges;

    public InMemorySocialGraphRepository() {
        this.outgoingEdges = new ConcurrentHashMap<>();
        this.incomingEdges = new ConcurrentHashMap<>();
    }

    @Override
    public void addEdge(UserId sourceUserId, UserId targetUserId, RelationshipType type) {
        if (sourceUserId == null || targetUserId == null || type == null) {
            throw new IllegalArgumentException("Source, target, and type cannot be null");
        }

        // Add to outgoing edges
        outgoingEdges
            .computeIfAbsent(sourceUserId, k -> new ConcurrentHashMap<>())
            .computeIfAbsent(type, k -> ConcurrentHashMap.newKeySet())
            .add(targetUserId);

        // Add to incoming edges (reverse index)
        incomingEdges
            .computeIfAbsent(targetUserId, k -> new ConcurrentHashMap<>())
            .computeIfAbsent(type, k -> ConcurrentHashMap.newKeySet())
            .add(sourceUserId);
    }

    @Override
    public void removeEdge(UserId sourceUserId, UserId targetUserId, RelationshipType type) {
        if (sourceUserId == null || targetUserId == null || type == null) {
            return;
        }

        // Remove from outgoing edges
        Map<RelationshipType, Set<UserId>> sourceEdges = outgoingEdges.get(sourceUserId);
        if (sourceEdges != null) {
            Set<UserId> targets = sourceEdges.get(type);
            if (targets != null) {
                targets.remove(targetUserId);
                if (targets.isEmpty()) {
                    sourceEdges.remove(type);
                }
            }
            if (sourceEdges.isEmpty()) {
                outgoingEdges.remove(sourceUserId);
            }
        }

        // Remove from incoming edges
        Map<RelationshipType, Set<UserId>> targetEdges = incomingEdges.get(targetUserId);
        if (targetEdges != null) {
            Set<UserId> sources = targetEdges.get(type);
            if (sources != null) {
                sources.remove(sourceUserId);
                if (sources.isEmpty()) {
                    targetEdges.remove(type);
                }
            }
            if (targetEdges.isEmpty()) {
                incomingEdges.remove(targetUserId);
            }
        }
    }

    @Override
    public boolean hasEdge(UserId sourceUserId, UserId targetUserId, RelationshipType type) {
        Map<RelationshipType, Set<UserId>> sourceEdges = outgoingEdges.get(sourceUserId);
        if (sourceEdges == null) {
            return false;
        }

        Set<UserId> targets = sourceEdges.get(type);
        return targets != null && targets.contains(targetUserId);
    }

    @Override
    public Set<UserId> getOutgoingNeighbors(UserId userId, RelationshipType type) {
        Map<RelationshipType, Set<UserId>> userEdges = outgoingEdges.get(userId);
        if (userEdges == null) {
            return Collections.emptySet();
        }

        Set<UserId> neighbors = userEdges.get(type);
        return neighbors != null ? new HashSet<>(neighbors) : Collections.emptySet();
    }

    @Override
    public Set<UserId> getIncomingNeighbors(UserId userId, RelationshipType type) {
        Map<RelationshipType, Set<UserId>> userEdges = incomingEdges.get(userId);
        if (userEdges == null) {
            return Collections.emptySet();
        }

        Set<UserId> neighbors = userEdges.get(type);
        return neighbors != null ? new HashSet<>(neighbors) : Collections.emptySet();
    }

    @Override
    public Set<UserId> getAllOutgoingNeighbors(UserId userId) {
        Map<RelationshipType, Set<UserId>> userEdges = outgoingEdges.get(userId);
        if (userEdges == null) {
            return Collections.emptySet();
        }

        return userEdges.values().stream()
            .flatMap(Set::stream)
            .collect(Collectors.toSet());
    }

    @Override
    public Set<UserId> getAllIncomingNeighbors(UserId userId) {
        Map<RelationshipType, Set<UserId>> userEdges = incomingEdges.get(userId);
        if (userEdges == null) {
            return Collections.emptySet();
        }

        return userEdges.values().stream()
            .flatMap(Set::stream)
            .collect(Collectors.toSet());
    }

    @Override
    public void removeAllEdges(UserId userId) {
        // Remove all outgoing edges
        Map<RelationshipType, Set<UserId>> userOutgoing = outgoingEdges.remove(userId);
        if (userOutgoing != null) {
            // Remove from incoming edges of all targets
            for (Map.Entry<RelationshipType, Set<UserId>> entry : userOutgoing.entrySet()) {
                RelationshipType type = entry.getKey();
                for (UserId target : entry.getValue()) {
                    Map<RelationshipType, Set<UserId>> targetIncoming = incomingEdges.get(target);
                    if (targetIncoming != null) {
                        Set<UserId> sources = targetIncoming.get(type);
                        if (sources != null) {
                            sources.remove(userId);
                        }
                    }
                }
            }
        }

        // Remove all incoming edges
        Map<RelationshipType, Set<UserId>> userIncoming = incomingEdges.remove(userId);
        if (userIncoming != null) {
            // Remove from outgoing edges of all sources
            for (Map.Entry<RelationshipType, Set<UserId>> entry : userIncoming.entrySet()) {
                RelationshipType type = entry.getKey();
                for (UserId source : entry.getValue()) {
                    Map<RelationshipType, Set<UserId>> sourceOutgoing = outgoingEdges.get(source);
                    if (sourceOutgoing != null) {
                        Set<UserId> targets = sourceOutgoing.get(type);
                        if (targets != null) {
                            targets.remove(userId);
                        }
                    }
                }
            }
        }
    }

    /**
     * Utility method for testing and debugging
     */
    public int getEdgeCount() {
        return outgoingEdges.values().stream()
            .mapToInt(typeMap -> typeMap.values().stream().mapToInt(Set::size).sum())
            .sum();
    }

    /**
     * Utility method to get node count
     */
    public int getNodeCount() {
        Set<UserId> allNodes = new HashSet<>();
        allNodes.addAll(outgoingEdges.keySet());
        allNodes.addAll(incomingEdges.keySet());
        return allNodes.size();
    }
}

