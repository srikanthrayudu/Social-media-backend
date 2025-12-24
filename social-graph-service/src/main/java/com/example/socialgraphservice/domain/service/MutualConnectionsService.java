package com.example.socialgraphservice.domain.service;

import com.example.socialgraphservice.domain.model.RelationshipType;
import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.domain.repository.SocialGraphRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Domain Service for computing mutual connections and graph-based queries.
 *
 * DDD PRINCIPLES:
 * - This is a DOMAIN SERVICE - contains domain logic that doesn't naturally fit
 * in entities
 * - Stateless and operates on domain abstractions
 * - Implements algorithms using domain concepts (User, Relationship,
 * SocialGraph)
 *
 * DOMAIN RESPONSIBILITY:
 * Compute relationships between users that involve multiple aggregates:
 * - Mutual followers (intersection of follower sets)
 * - Mutual trusts
 * - Common connections
 * - Degree of separation (future: BFS traversal)
 *
 * GRAPH ALGORITHMS:
 * All algorithms operate on the SocialGraphRepository abstraction,
 * making them portable across different graph storage backends.
 */
public class MutualConnectionsService {

    private final SocialGraphRepository socialGraphRepository;

    public MutualConnectionsService(SocialGraphRepository socialGraphRepository) {
        if (socialGraphRepository == null) {
            throw new IllegalArgumentException("SocialGraphRepository cannot be null");
        }
        this.socialGraphRepository = socialGraphRepository;
    }

    /**
     * Find users that both userA and userB follow
     *
     * ALGORITHM: Set intersection
     * Time Complexity: O(min(|A|, |B|)) where A, B are follower sets
     *
     * @param userAId First user
     * @param userBId Second user
     * @return Set of user IDs that both users follow
     */
    public Set<UserId> findMutualFollows(UserId userAId, UserId userBId) {
        Set<UserId> userAFollows = socialGraphRepository.getOutgoingNeighbors(userAId, RelationshipType.FOLLOWS);
        Set<UserId> userBFollows = socialGraphRepository.getOutgoingNeighbors(userBId, RelationshipType.FOLLOWS);

        return intersection(userAFollows, userBFollows);
    }

    /**
     * Find users that both follow userA and userB (common followers)
     *
     * @param userAId First user
     * @param userBId Second user
     * @return Set of user IDs that follow both users
     */
    public Set<UserId> findCommonFollowers(UserId userAId, UserId userBId) {
        Set<UserId> userAFollowers = socialGraphRepository.getIncomingNeighbors(userAId, RelationshipType.FOLLOWS);
        Set<UserId> userBFollowers = socialGraphRepository.getIncomingNeighbors(userBId, RelationshipType.FOLLOWS);

        return intersection(userAFollowers, userBFollowers);
    }

    /**
     * Find users that both userA and userB trust
     *
     * @param userAId First user
     * @param userBId Second user
     * @return Set of mutually trusted user IDs
     */
    public Set<UserId> findMutualTrusts(UserId userAId, UserId userBId) {
        Set<UserId> userATrusts = socialGraphRepository.getOutgoingNeighbors(userAId, RelationshipType.TRUSTS);
        Set<UserId> userBTrusts = socialGraphRepository.getOutgoingNeighbors(userBId, RelationshipType.TRUSTS);

        return intersection(userATrusts, userBTrusts);
    }

    /**
     * Check if two users have a bidirectional follow relationship
     *
     * @param userAId First user
     * @param userBId Second user
     * @return true if both users follow each other
     */
    public boolean areMutualFollowers(UserId userAId, UserId userBId) {
        return socialGraphRepository.hasEdge(userAId, userBId, RelationshipType.FOLLOWS) &&
                socialGraphRepository.hasEdge(userBId, userAId, RelationshipType.FOLLOWS);
    }

    /**
     * Get the count of mutual follows between two users
     *
     * @param userAId First user
     * @param userBId Second user
     * @return Number of users both follow
     */
    public int getMutualFollowsCount(UserId userAId, UserId userBId) {
        return findMutualFollows(userAId, userBId).size();
    }

    /**
     * Find suggested connections for a user based on mutual follows
     * (friends of friends who the user doesn't follow yet)
     *
     * ALGORITHM:
     * 1. Get all users that the user follows
     * 2. For each followed user, get who they follow
     * 3. Remove users already followed and the user themselves
     * 4. Return recommendations sorted by frequency
     *
     * @param userId The user to find suggestions for
     * @param limit  Maximum number of suggestions
     * @return Ordered list of suggested user IDs
     */
    public List<UserId> suggestConnections(UserId userId, int limit) {
        Set<UserId> userFollows = socialGraphRepository.getOutgoingNeighbors(userId, RelationshipType.FOLLOWS);
        Set<UserId> blockedUsers = socialGraphRepository.getOutgoingNeighbors(userId, RelationshipType.BLOCKS);

        // Count frequency of second-degree connections
        Map<UserId, Integer> suggestionScores = new HashMap<>();

        for (UserId followedUser : userFollows) {
            Set<UserId> secondDegree = socialGraphRepository.getOutgoingNeighbors(followedUser,
                    RelationshipType.FOLLOWS);

            for (UserId candidate : secondDegree) {
                // Skip self, already followed, and blocked users
                if (candidate.equals(userId) ||
                        userFollows.contains(candidate) ||
                        blockedUsers.contains(candidate)) {
                    continue;
                }

                suggestionScores.merge(candidate, 1, (a, b) -> b == null ? a : a + b);
            }
        }

        // Sort by score descending and limit
        return suggestionScores.entrySet().stream()
                .sorted(Map.Entry.<UserId, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Calculate the degree of separation between two users using BFS
     *
     * ALGORITHM: Breadth-First Search on the follow graph
     * Returns the shortest path length, or -1 if no path exists
     *
     * @param sourceUserId Starting user
     * @param targetUserId Target user
     * @param maxDepth     Maximum depth to search
     * @return Degree of separation, or -1 if not connected
     */
    public int calculateDegreeOfSeparation(UserId sourceUserId, UserId targetUserId, int maxDepth) {
        if (sourceUserId.equals(targetUserId)) {
            return 0;
        }

        Queue<UserId> queue = new LinkedList<>();
        Map<UserId, Integer> distances = new HashMap<>();

        queue.offer(sourceUserId);
        distances.put(sourceUserId, 0);

        while (!queue.isEmpty()) {
            UserId current = queue.poll();
            int currentDistance = distances.get(current);

            if (currentDistance >= maxDepth) {
                continue;
            }

            Set<UserId> neighbors = socialGraphRepository.getOutgoingNeighbors(current, RelationshipType.FOLLOWS);

            for (UserId neighbor : neighbors) {
                if (!distances.containsKey(neighbor)) {
                    int newDistance = currentDistance + 1;
                    distances.put(neighbor, newDistance);

                    if (neighbor.equals(targetUserId)) {
                        return newDistance;
                    }

                    queue.offer(neighbor);
                }
            }
        }

        return -1; // Not connected
    }

    /**
     * Helper method for set intersection
     */
    private Set<UserId> intersection(Set<UserId> setA, Set<UserId> setB) {
        Set<UserId> result = new HashSet<>(setA);
        result.retainAll(setB);
        return result;
    }
}
