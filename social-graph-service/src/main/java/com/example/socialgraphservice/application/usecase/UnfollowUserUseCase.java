package com.example.socialgraphservice.application.usecase;

import com.example.socialgraphservice.domain.model.RelationshipType;
import com.example.socialgraphservice.domain.model.User;
import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.domain.repository.SocialGraphRepository;
import com.example.socialgraphservice.domain.repository.UserRepository;
import com.example.socialgraphservice.infrastructure.integration.client.FeedServiceClient;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Component;

/**
 * Use Case: Unfollow a user
 *
 * APPLICATION LAYER RESPONSIBILITY:
 * - Orchestrate the unfollowing operation
 * - Keep aggregate and graph in sync
 * - Notify Feed Service
 */
@Component
@Observed(name = "unfollow.user.usecase")
public class UnfollowUserUseCase {

    private final UserRepository userRepository;
    private final SocialGraphRepository socialGraphRepository;
    private final FeedServiceClient feedServiceClient;

    public UnfollowUserUseCase(UserRepository userRepository,
            SocialGraphRepository socialGraphRepository,
            FeedServiceClient feedServiceClient) {
        if (userRepository == null || socialGraphRepository == null) {
            throw new IllegalArgumentException("Repositories cannot be null");
        }
        this.userRepository = userRepository;
        this.socialGraphRepository = socialGraphRepository;
        this.feedServiceClient = feedServiceClient;
    }

    /**
     * Execute the unfollow user use case
     *
     * @param followerId The user who wants to unfollow
     * @param followeeId The user to be unfollowed
     */
    public void execute(UserId followerId, UserId followeeId) {
        if (followerId == null || followeeId == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        // Load the follower aggregate
        User follower = userRepository.findById(followerId).orElse(null);

        if (follower != null) {
            // Execute domain logic
            follower.removeRelationship(followeeId, RelationshipType.FOLLOWS);

            // Persist changes
            userRepository.save(follower);
        }

        // Update graph (idempotent operation)
        socialGraphRepository.removeEdge(followerId, followeeId, RelationshipType.FOLLOWS);

        // Notify Feed Service
        if (feedServiceClient != null) {
            try {
                feedServiceClient.notifyUserUnfollowed(
                        followerId.value(),
                        followeeId.value());
            } catch (Exception e) {
                // Log but don't fail
            }
        }
    }
}
