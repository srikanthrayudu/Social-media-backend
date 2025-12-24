package com.example.socialgraphservice.application.usecase;

import com.example.socialgraphservice.domain.model.User;
import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.domain.repository.SocialGraphRepository;
import com.example.socialgraphservice.domain.repository.UserRepository;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Component;

/**
 * Use Case: Block a user
 *
 * APPLICATION LAYER RESPONSIBILITY:
 * - Orchestrate the blocking operation
 * - The User aggregate enforces the business rule:
 *   "Blocking removes follow/trust relationships"
 */
@Component
@Observed(name = "block.user.usecase")
public class BlockUserUseCase {

    private final UserRepository userRepository;
    private final SocialGraphRepository socialGraphRepository;

    public BlockUserUseCase(UserRepository userRepository,
                           SocialGraphRepository socialGraphRepository) {
        if (userRepository == null || socialGraphRepository == null) {
            throw new IllegalArgumentException("Repositories cannot be null");
        }
        this.userRepository = userRepository;
        this.socialGraphRepository = socialGraphRepository;
    }

    /**
     * Execute the block user use case
     *
     * @param blockerId The user who wants to block
     * @param blockedId The user to be blocked
     */
    public void execute(UserId blockerId, UserId blockedId) {
        if (blockerId == null || blockedId == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }
        if (blockerId.equals(blockedId)) {
            throw new IllegalArgumentException("A user cannot block themselves");
        }

        // Load or create blocker aggregate
        User blocker = userRepository.findById(blockerId)
            .orElseGet(() -> {
                User newUser = User.create(blockerId);
                return userRepository.save(newUser);
            });

        // Ensure blocked user exists
        if (!userRepository.exists(blockedId)) {
            User newUser = User.create(blockedId);
            userRepository.save(newUser);
        }

        // Execute domain logic - removes follow/trust and adds block
        blocker.block(blockedId);

        // Persist aggregate
        userRepository.save(blocker);

        // Sync graph - the aggregate's block() method already removed follows/trusts
        // So we need to sync the graph to match
        blocker.getOutgoingRelationships().forEach(relationship -> {
            if (relationship.getTargetUserId().equals(blockedId)) {
                socialGraphRepository.addEdge(
                    blockerId,
                    blockedId,
                    relationship.getType()
                );
            }
        });

        // Explicitly ensure old relationships are removed from graph
        // (The aggregate already removed them, but we need to sync the graph)
        socialGraphRepository.removeEdge(blockerId, blockedId,
            com.example.socialgraphservice.domain.model.RelationshipType.FOLLOWS);
        socialGraphRepository.removeEdge(blockerId, blockedId,
            com.example.socialgraphservice.domain.model.RelationshipType.TRUSTS);
        socialGraphRepository.addEdge(blockerId, blockedId,
            com.example.socialgraphservice.domain.model.RelationshipType.BLOCKS);
    }
}

