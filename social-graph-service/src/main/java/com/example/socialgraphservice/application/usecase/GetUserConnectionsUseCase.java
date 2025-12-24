package com.example.socialgraphservice.application.usecase;

import com.example.socialgraphservice.domain.model.RelationshipType;
import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.domain.repository.SocialGraphRepository;
import com.example.socialgraphservice.domain.service.MutualConnectionsService;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Use Case: Get user's social graph information
 *
 * APPLICATION LAYER RESPONSIBILITY:
 * - Aggregate data from multiple domain services
 * - Provide a comprehensive view of a user's connections
 */
@Component
@Observed(name = "get.user.connections.usecase")
public class GetUserConnectionsUseCase {

    private final SocialGraphRepository socialGraphRepository;
    private final MutualConnectionsService mutualConnectionsService;

    public GetUserConnectionsUseCase(SocialGraphRepository socialGraphRepository,
                                    MutualConnectionsService mutualConnectionsService) {
        if (socialGraphRepository == null || mutualConnectionsService == null) {
            throw new IllegalArgumentException("Dependencies cannot be null");
        }
        this.socialGraphRepository = socialGraphRepository;
        this.mutualConnectionsService = mutualConnectionsService;
    }

    /**
     * Get all users that a user follows
     */
    public Set<UserId> getFollowing(UserId userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return socialGraphRepository.getOutgoingNeighbors(userId, RelationshipType.FOLLOWS);
    }

    /**
     * Get all users that follow a user (followers)
     */
    public Set<UserId> getFollowers(UserId userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return socialGraphRepository.getIncomingNeighbors(userId, RelationshipType.FOLLOWS);
    }

    /**
     * Get users blocked by this user
     */
    public Set<UserId> getBlockedUsers(UserId userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return socialGraphRepository.getOutgoingNeighbors(userId, RelationshipType.BLOCKS);
    }

    /**
     * Get users that this user trusts
     */
    public Set<UserId> getTrustedUsers(UserId userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return socialGraphRepository.getOutgoingNeighbors(userId, RelationshipType.TRUSTS);
    }

    /**
     * Get suggested connections for a user (friends of friends)
     */
    public List<UserId> getSuggestedConnections(UserId userId, int limit) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (limit <= 0) {
            limit = 10;
        }
        return mutualConnectionsService.suggestConnections(userId, limit);
    }

    /**
     * Calculate degree of separation between two users
     */
    public int getDegreeOfSeparation(UserId sourceUserId, UserId targetUserId) {
        if (sourceUserId == null || targetUserId == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }
        return mutualConnectionsService.calculateDegreeOfSeparation(sourceUserId, targetUserId, 6);
    }
}

