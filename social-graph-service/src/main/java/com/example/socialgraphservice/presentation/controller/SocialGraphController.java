package com.example.socialgraphservice.presentation.controller;

import com.example.socialgraphservice.application.usecase.*;
import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.presentation.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * REST Controller for Social Graph operations
 *
 * PRESENTATION LAYER PRINCIPLES:
 * - THIN controller - no business logic
 * - Delegates to application use cases
 * - Converts between DTOs and domain types
 * - Handles HTTP concerns only
 *
 * DDD BOUNDARY:
 * This is the ENTRY POINT to the application.
 * All domain logic is executed through use cases.
 */
@RestController
@RequestMapping("/api/v1/social-graph")
public class SocialGraphController {

    private final FollowUserUseCase followUserUseCase;
    private final UnfollowUserUseCase unfollowUserUseCase;
    private final BlockUserUseCase blockUserUseCase;
    private final GetUserConnectionsUseCase getUserConnectionsUseCase;
    private final GetMutualConnectionsUseCase getMutualConnectionsUseCase;

    public SocialGraphController(FollowUserUseCase followUserUseCase,
                                UnfollowUserUseCase unfollowUserUseCase,
                                BlockUserUseCase blockUserUseCase,
                                GetUserConnectionsUseCase getUserConnectionsUseCase,
                                GetMutualConnectionsUseCase getMutualConnectionsUseCase) {
        this.followUserUseCase = followUserUseCase;
        this.unfollowUserUseCase = unfollowUserUseCase;
        this.blockUserUseCase = blockUserUseCase;
        this.getUserConnectionsUseCase = getUserConnectionsUseCase;
        this.getMutualConnectionsUseCase = getMutualConnectionsUseCase;
    }

    /**
     * Follow a user
     * POST /api/v1/social-graph/follow
     */
    @PostMapping("/follow")
    public ResponseEntity<String> followUser(@RequestBody FollowRequest request) {
        try {
            UserId followerId = UserId.of(request.getFollowerId());
            UserId followeeId = UserId.of(request.getFolloweeId());

            followUserUseCase.execute(followerId, followeeId);

            return ResponseEntity.ok("User followed successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    /**
     * Unfollow a user
     * POST /api/v1/social-graph/unfollow
     */
    @PostMapping("/unfollow")
    public ResponseEntity<String> unfollowUser(@RequestBody FollowRequest request) {
        try {
            UserId followerId = UserId.of(request.getFollowerId());
            UserId followeeId = UserId.of(request.getFolloweeId());

            unfollowUserUseCase.execute(followerId, followeeId);

            return ResponseEntity.ok("User unfollowed successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Block a user
     * POST /api/v1/social-graph/block
     */
    @PostMapping("/block")
    public ResponseEntity<String> blockUser(@RequestBody FollowRequest request) {
        try {
            UserId blockerId = UserId.of(request.getFollowerId());
            UserId blockedId = UserId.of(request.getFolloweeId());

            blockUserUseCase.execute(blockerId, blockedId);

            return ResponseEntity.ok("User blocked successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    /**
     * Get user's connections (following, followers, blocked, etc.)
     * GET /api/v1/social-graph/users/{userId}/connections
     */
    @GetMapping("/users/{userId}/connections")
    public ResponseEntity<UserConnectionsResponse> getUserConnections(
            @PathVariable String userId,
            @RequestParam(defaultValue = "10") int suggestionsLimit) {
        try {
            UserId userIdObj = UserId.of(userId);

            UserConnectionsResponse response = new UserConnectionsResponse();
            response.setUserId(userId);

            // Convert domain types to DTOs
            response.setFollowing(convertToStringSet(
                getUserConnectionsUseCase.getFollowing(userIdObj)));
            response.setFollowers(convertToStringSet(
                getUserConnectionsUseCase.getFollowers(userIdObj)));
            response.setBlockedUsers(convertToStringSet(
                getUserConnectionsUseCase.getBlockedUsers(userIdObj)));
            response.setTrustedUsers(convertToStringSet(
                getUserConnectionsUseCase.getTrustedUsers(userIdObj)));
            response.setSuggestedConnections(
                getUserConnectionsUseCase.getSuggestedConnections(userIdObj, suggestionsLimit)
                    .stream()
                    .map(UserId::getValue)
                    .collect(Collectors.toList())
            );

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get mutual connections between two users
     * GET /api/v1/social-graph/mutual-connections
     */
    @GetMapping("/mutual-connections")
    public ResponseEntity<MutualConnectionsResponse> getMutualConnections(
            @RequestParam String userAId,
            @RequestParam String userBId) {
        try {
            UserId userA = UserId.of(userAId);
            UserId userB = UserId.of(userBId);

            MutualConnectionsResponse response = new MutualConnectionsResponse();
            response.setUserAId(userAId);
            response.setUserBId(userBId);

            Set<UserId> mutualFollows = getMutualConnectionsUseCase.execute(userA, userB);
            response.setMutualFollows(convertToStringSet(mutualFollows));
            response.setMutualFollowsCount(mutualFollows.size());

            response.setCommonFollowers(convertToStringSet(
                getMutualConnectionsUseCase.getCommonFollowers(userA, userB)));

            response.setAreMutualFollowers(
                getMutualConnectionsUseCase.areMutualFollowers(userA, userB));

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get followers of a user
     * GET /api/v1/social-graph/users/{userId}/followers
     */
    @GetMapping("/users/{userId}/followers")
    public ResponseEntity<Set<String>> getFollowers(@PathVariable String userId) {
        try {
            UserId userIdObj = UserId.of(userId);
            Set<UserId> followers = getUserConnectionsUseCase.getFollowers(userIdObj);
            return ResponseEntity.ok(convertToStringSet(followers));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get users that a user follows
     * GET /api/v1/social-graph/users/{userId}/following
     */
    @GetMapping("/users/{userId}/following")
    public ResponseEntity<Set<String>> getFollowing(@PathVariable String userId) {
        try {
            UserId userIdObj = UserId.of(userId);
            Set<UserId> following = getUserConnectionsUseCase.getFollowing(userIdObj);
            return ResponseEntity.ok(convertToStringSet(following));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get degree of separation between two users
     * GET /api/v1/social-graph/degree-of-separation
     */
    @GetMapping("/degree-of-separation")
    public ResponseEntity<Integer> getDegreeOfSeparation(
            @RequestParam String sourceUserId,
            @RequestParam String targetUserId) {
        try {
            UserId source = UserId.of(sourceUserId);
            UserId target = UserId.of(targetUserId);

            int degree = getUserConnectionsUseCase.getDegreeOfSeparation(source, target);
            return ResponseEntity.ok(degree);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Helper method to convert Set<UserId> to Set<String>
     */
    private Set<String> convertToStringSet(Set<UserId> userIds) {
        return userIds.stream()
            .map(UserId::getValue)
            .collect(Collectors.toSet());
    }
}

