package com.example.socialgraphservice.application.usecase;

import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.domain.service.MutualConnectionsService;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Use Case: Get mutual connections between two users
 *
 * APPLICATION LAYER RESPONSIBILITY:
 * - Delegate to domain service for complex graph algorithms
 * - Provide a clean interface for presentation layer
 */
@Component
@Observed(name = "get.mutual.connections.usecase")
public class GetMutualConnectionsUseCase {

    private final MutualConnectionsService mutualConnectionsService;

    public GetMutualConnectionsUseCase(MutualConnectionsService mutualConnectionsService) {
        if (mutualConnectionsService == null) {
            throw new IllegalArgumentException("MutualConnectionsService cannot be null");
        }
        this.mutualConnectionsService = mutualConnectionsService;
    }

    /**
     * Get mutual follows between two users
     *
     * @param userAId First user
     * @param userBId Second user
     * @return Set of user IDs that both users follow
     */
    public Set<UserId> execute(UserId userAId, UserId userBId) {
        if (userAId == null || userBId == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        return mutualConnectionsService.findMutualFollows(userAId, userBId);
    }

    /**
     * Get common followers of two users
     *
     * @param userAId First user
     * @param userBId Second user
     * @return Set of user IDs that follow both users
     */
    public Set<UserId> getCommonFollowers(UserId userAId, UserId userBId) {
        if (userAId == null || userBId == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        return mutualConnectionsService.findCommonFollowers(userAId, userBId);
    }

    /**
     * Check if two users follow each other
     *
     * @param userAId First user
     * @param userBId Second user
     * @return true if mutual followers
     */
    public boolean areMutualFollowers(UserId userAId, UserId userBId) {
        if (userAId == null || userBId == null) {
            return false;
        }

        return mutualConnectionsService.areMutualFollowers(userAId, userBId);
    }
}

