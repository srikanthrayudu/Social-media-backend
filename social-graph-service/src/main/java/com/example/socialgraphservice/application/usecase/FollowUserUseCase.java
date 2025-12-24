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
 * Use Case: Follow a user
 *
 * APPLICATION LAYER RESPONSIBILITY:
 * - Orchestrate domain operations
 * - Coordinate between repositories
 * - Handle cross-aggregate transactions
 * - Notify external services (Feed Service)
 * - NO business rules (those are in domain)
 *
 * FLOW:
 * 1. Load source user aggregate
 * 2. Execute domain method (which enforces business rules)
 * 3. Persist changes to both repositories
 * 4. Keep User aggregate and Graph in sync
 * 5. Notify Feed Service for feed personalization
 */
@Component
@Observed(name = "follow.user.usecase")
public class FollowUserUseCase {

    private final UserRepository userRepository;
    private final SocialGraphRepository socialGraphRepository;
    private final FeedServiceClient feedServiceClient;

    public FollowUserUseCase(UserRepository userRepository,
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
     * Execute the follow user use case
     *
     * @param followerId The user who wants to follow
     * @param followeeId The user to be followed
     * @throws IllegalArgumentException if user IDs are invalid
     * @throws IllegalStateException    if business rules are violated (e.g.,
     *                                  blocked user)
     */
    public void execute(UserId followerId, UserId followeeId) {
        // Validation
        if (followerId == null) {
            throw new IllegalArgumentException("Follower ID cannot be null");
        }
        if (followeeId == null) {
            throw new IllegalArgumentException("Followee ID cannot be null");
        }
        if (followerId.equals(followeeId)) {
            throw new IllegalArgumentException("A user cannot follow themselves");
        }

        // Ensure both users exist (or create them if needed - depending on business
        // rules)
        User follower = userRepository.findById(followerId)
                .orElseGet(() -> {
                    User newUser = User.create(followerId);
                    return userRepository.save(newUser);
                });

        // Ensure followee exists (at least as a node in the graph)
        if (!userRepository.exists(followeeId)) {
            User newUser = User.create(followeeId);
            userRepository.save(newUser);
        }

        // Execute domain logic - this enforces business rules
        follower.addRelationship(followeeId, RelationshipType.FOLLOWS);

        // Persist changes
        userRepository.save(follower);
        socialGraphRepository.addEdge(followerId, followeeId, RelationshipType.FOLLOWS);

        // Notify Feed Service for feed personalization (async, non-blocking)
        if (feedServiceClient != null) {
            try {
                feedServiceClient.notifyUserFollowed(
                        followerId.value(),
                        followeeId.value());
            } catch (Exception e) {
                // Log but don't fail the operation
                // Feed notification is non-critical
            }
        }
    }
}
