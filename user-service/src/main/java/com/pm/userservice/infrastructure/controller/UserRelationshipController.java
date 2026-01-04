package com.pm.userservice.infrastructure.controller;

import com.pm.userservice.application.service.UserRelationshipService;
import com.pm.userservice.domain.relationships.StoryHiddenFrom;
import com.pm.userservice.domain.relationships.UserBlock;
import com.pm.userservice.domain.relationships.UserRestriction;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for user relationship management.
 * Provides endpoints for blocking, restricting, and story visibility management.
 */
@RestController
@RequestMapping("/api/v1/users/relationships/{userId}")
@Tag(name = "User Relationships", description = "Manage user blocks, restrictions, and story visibility")
public class UserRelationshipController {

    private final UserRelationshipService relationshipService;

    public UserRelationshipController(UserRelationshipService relationshipService) {
        this.relationshipService = relationshipService;
    }

    // ==================== BLOCK ENDPOINTS ====================

    @PostMapping("/blocks/{targetUserId}")
    @Operation(summary = "Block a user", description = "Block another user from interacting with you")
    public ResponseEntity<BlockResponse> blockUser(
            @PathVariable Long userId,
            @PathVariable Long targetUserId,
            @RequestBody(required = false) BlockRequest request) {
        String reason = request != null ? request.reason() : null;
        UserBlock block = relationshipService.blockUser(userId, targetUserId, reason);
        return ResponseEntity.ok(new BlockResponse(
                block.getBlocker().getId(),
                block.getBlocked().getId(),
                block.getReason(),
                block.getCreatedAt().toString()
        ));
    }

    @DeleteMapping("/blocks/{targetUserId}")
    @Operation(summary = "Unblock a user", description = "Remove a user from your block list")
    public ResponseEntity<Void> unblockUser(
            @PathVariable Long userId,
            @PathVariable Long targetUserId) {
        relationshipService.unblockUser(userId, targetUserId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/blocks")
    @Operation(summary = "Get blocked users", description = "Get list of users you have blocked")
    public ResponseEntity<Page<BlockResponse>> getBlockedUsers(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<UserBlock> blocks = relationshipService.getBlockedUsers(userId, PageRequest.of(page, size));
        Page<BlockResponse> response = blocks.map(b -> new BlockResponse(
                b.getBlocker().getId(),
                b.getBlocked().getId(),
                b.getReason(),
                b.getCreatedAt().toString()
        ));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/blocks/ids")
    @Operation(summary = "Get blocked user IDs", description = "Get list of blocked user IDs")
    public ResponseEntity<List<Long>> getBlockedUserIds(@PathVariable Long userId) {
        return ResponseEntity.ok(relationshipService.getBlockedUserIds(userId));
    }

    @GetMapping("/blocks/{targetUserId}/status")
    @Operation(summary = "Check block status", description = "Check if a user is blocked")
    public ResponseEntity<BlockStatusResponse> checkBlockStatus(
            @PathVariable Long userId,
            @PathVariable Long targetUserId) {
        boolean isBlocked = relationshipService.isBlocked(userId, targetUserId);
        boolean isBidirectional = relationshipService.isBlockedBidirectional(userId, targetUserId);
        return ResponseEntity.ok(new BlockStatusResponse(isBlocked, isBidirectional));
    }

    // ==================== RESTRICTION ENDPOINTS ====================

    @PostMapping("/restrictions/{targetUserId}")
    @Operation(summary = "Restrict a user", description = "Restrict a user's interactions with your content")
    public ResponseEntity<RestrictionResponse> restrictUser(
            @PathVariable Long userId,
            @PathVariable Long targetUserId,
            @RequestBody(required = false) RestrictionRequest request) {
        String restrictionType = request != null ? request.restrictionType() : "COMMENT_LIMIT";
        String reason = request != null ? request.reason() : null;
        UserRestriction restriction = relationshipService.restrictUser(userId, targetUserId, restrictionType, reason);
        return ResponseEntity.ok(new RestrictionResponse(
                restriction.getRestrictor().getId(),
                restriction.getRestricted().getId(),
                restriction.getRestrictionType(),
                restriction.getReason(),
                restriction.getCreatedAt().toString()
        ));
    }

    @DeleteMapping("/restrictions/{targetUserId}")
    @Operation(summary = "Unrestrict a user", description = "Remove restrictions from a user")
    public ResponseEntity<Void> unrestrictUser(
            @PathVariable Long userId,
            @PathVariable Long targetUserId) {
        relationshipService.unrestrictUser(userId, targetUserId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/restrictions")
    @Operation(summary = "Get restricted users", description = "Get list of users you have restricted")
    public ResponseEntity<Page<RestrictionResponse>> getRestrictedUsers(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<UserRestriction> restrictions = relationshipService.getRestrictedUsers(userId, PageRequest.of(page, size));
        Page<RestrictionResponse> response = restrictions.map(r -> new RestrictionResponse(
                r.getRestrictor().getId(),
                r.getRestricted().getId(),
                r.getRestrictionType(),
                r.getReason(),
                r.getCreatedAt().toString()
        ));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/restrictions/ids")
    @Operation(summary = "Get restricted user IDs", description = "Get list of restricted user IDs")
    public ResponseEntity<List<Long>> getRestrictedUserIds(@PathVariable Long userId) {
        return ResponseEntity.ok(relationshipService.getRestrictedUserIds(userId));
    }

    @GetMapping("/restrictions/{targetUserId}/status")
    @Operation(summary = "Check restriction status", description = "Check if a user is restricted")
    public ResponseEntity<RestrictionStatusResponse> checkRestrictionStatus(
            @PathVariable Long userId,
            @PathVariable Long targetUserId) {
        boolean isRestricted = relationshipService.isRestricted(userId, targetUserId);
        return ResponseEntity.ok(new RestrictionStatusResponse(isRestricted));
    }

    // ==================== STORY HIDDEN ENDPOINTS ====================

    @PostMapping("/story-hidden/{targetUserId}")
    @Operation(summary = "Hide stories from user", description = "Hide your stories from a specific user")
    public ResponseEntity<StoryHiddenResponse> hideStoryFromUser(
            @PathVariable Long userId,
            @PathVariable Long targetUserId) {
        StoryHiddenFrom hidden = relationshipService.hideStoryFromUser(userId, targetUserId);
        return ResponseEntity.ok(new StoryHiddenResponse(
                hidden.getOwner().getId(),
                hidden.getHiddenUser().getId(),
                hidden.getCreatedAt().toString()
        ));
    }

    @DeleteMapping("/story-hidden/{targetUserId}")
    @Operation(summary = "Unhide stories from user", description = "Allow a user to see your stories again")
    public ResponseEntity<Void> unhideStoryFromUser(
            @PathVariable Long userId,
            @PathVariable Long targetUserId) {
        relationshipService.unhideStoryFromUser(userId, targetUserId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/story-hidden")
    @Operation(summary = "Get hidden story users", description = "Get list of users hidden from your stories")
    public ResponseEntity<List<StoryHiddenResponse>> getHiddenStoryUsers(@PathVariable Long userId) {
        List<StoryHiddenFrom> hiddenList = relationshipService.getHiddenFromList(userId);
        List<StoryHiddenResponse> response = hiddenList.stream()
                .map(h -> new StoryHiddenResponse(
                        h.getOwner().getId(),
                        h.getHiddenUser().getId(),
                        h.getCreatedAt().toString()
                ))
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/story-hidden/ids")
    @Operation(summary = "Get hidden story user IDs", description = "Get list of user IDs hidden from stories")
    public ResponseEntity<List<Long>> getHiddenStoryUserIds(@PathVariable Long userId) {
        return ResponseEntity.ok(relationshipService.getHiddenStoryUserIds(userId));
    }

    @GetMapping("/story-hidden/{viewerId}/can-view")
    @Operation(summary = "Check story visibility", description = "Check if a user can view your stories")
    public ResponseEntity<StoryVisibilityResponse> canViewStories(
            @PathVariable Long userId,
            @PathVariable Long viewerId) {
        boolean canView = relationshipService.canViewStories(userId, viewerId);
        return ResponseEntity.ok(new StoryVisibilityResponse(canView));
    }

    // ==================== DTO RECORDS ====================

    public record BlockRequest(String reason) {}
    public record BlockResponse(Long blockerId, Long blockedId, String reason, String createdAt) {}
    public record BlockStatusResponse(boolean isBlocked, boolean isBidirectional) {}

    public record RestrictionRequest(String restrictionType, String reason) {}
    public record RestrictionResponse(Long restrictorId, Long restrictedId, String restrictionType, String reason, String createdAt) {}
    public record RestrictionStatusResponse(boolean isRestricted) {}

    public record StoryHiddenResponse(Long ownerId, Long hiddenUserId, String createdAt) {}
    public record StoryVisibilityResponse(boolean canView) {}
}

