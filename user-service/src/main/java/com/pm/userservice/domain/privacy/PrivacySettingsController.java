package com.pm.userservice.domain.privacy;

import com.pm.userservice.application.dto.SettingsDtos.*;
import com.pm.userservice.application.service.SettingsService;
import com.pm.userservice.application.service.UserRelationshipService;
import com.pm.userservice.domain.relationships.UserBlock;
import com.pm.userservice.domain.relationships.UserRestriction;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Privacy Settings Controller
 *
 * Manages all privacy-related settings including:
 * - Account privacy (public/private)
 * - Blocked users
 * - Restricted users
 * - Story visibility
 * - Comment settings
 * - Message settings
 */
@RestController
@RequestMapping("/api/v1/users/privacy")
@Tag(name = "Privacy Settings", description = "User privacy and blocking management")
public class PrivacySettingsController {

    private final SettingsService settingsService;
    private final UserRelationshipService relationshipService;

    public PrivacySettingsController(SettingsService settingsService,
                                     UserRelationshipService relationshipService) {
        this.settingsService = settingsService;
        this.relationshipService = relationshipService;
    }

    // ==================== PRIVACY SETTINGS ====================

    @GetMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get privacy settings", description = "Get all privacy settings for a user")
    public ResponseEntity<PrivacySettings> getPrivacySettings(@PathVariable Long userId) {
        SettingsResponse settings = settingsService.getUserSettings(userId);
        return ResponseEntity.ok(settings.privacySettings());
    }

    @PutMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update privacy settings", description = "Update privacy-related settings")
    public ResponseEntity<PrivacySettings> updatePrivacySettings(
            @PathVariable Long userId,
            @RequestBody UpdatePrivacySettingsRequest request) {
        SettingsResponse settings = settingsService.updatePrivacySettings(userId, request);
        return ResponseEntity.ok(settings.privacySettings());
    }

    @PutMapping("/{userId}/account-visibility")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Toggle private account", description = "Set account to public or private")
    public ResponseEntity<PrivacySettings> updateAccountVisibility(
            @PathVariable Long userId,
            @RequestBody AccountVisibilityRequest request) {
        UpdatePrivacySettingsRequest updateRequest = new UpdatePrivacySettingsRequest(
                request.privateAccount(), null, null, null, null, null, null);
        SettingsResponse settings = settingsService.updatePrivacySettings(userId, updateRequest);
        return ResponseEntity.ok(settings.privacySettings());
    }

    // ==================== BLOCKED USERS ====================

    @GetMapping("/{userId}/blocked")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get blocked users", description = "Get list of blocked users")
    public ResponseEntity<Page<BlockedUserResponse>> getBlockedUsers(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<UserBlock> blocks = relationshipService.getBlockedUsers(userId, PageRequest.of(page, size));
        Page<BlockedUserResponse> response = blocks.map(b -> new BlockedUserResponse(
                b.getBlocked().getId(),
                b.getBlocked().getUsername(),
                b.getReason(),
                b.getCreatedAt().toString()
        ));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userId}/blocked/ids")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get blocked user IDs", description = "Get list of blocked user IDs")
    public ResponseEntity<List<Long>> getBlockedUserIds(@PathVariable Long userId) {
        return ResponseEntity.ok(relationshipService.getBlockedUserIds(userId));
    }

    @PostMapping("/{userId}/blocked/{targetUserId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Block a user", description = "Block a user from interacting with you")
    public ResponseEntity<BlockedUserResponse> blockUser(
            @PathVariable Long userId,
            @PathVariable Long targetUserId,
            @RequestBody(required = false) BlockReasonRequest request) {
        String reason = request != null ? request.reason() : null;
        UserBlock block = relationshipService.blockUser(userId, targetUserId, reason);
        return ResponseEntity.ok(new BlockedUserResponse(
                block.getBlocked().getId(),
                block.getBlocked().getUsername(),
                block.getReason(),
                block.getCreatedAt().toString()
        ));
    }

    @DeleteMapping("/{userId}/blocked/{targetUserId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Unblock a user", description = "Remove a user from your block list")
    public ResponseEntity<Void> unblockUser(
            @PathVariable Long userId,
            @PathVariable Long targetUserId) {
        relationshipService.unblockUser(userId, targetUserId);
        return ResponseEntity.noContent().build();
    }

    // ==================== RESTRICTED USERS ====================

    @GetMapping("/{userId}/restricted")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get restricted users", description = "Get list of restricted users")
    public ResponseEntity<Page<RestrictedUserResponse>> getRestrictedUsers(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<UserRestriction> restrictions = relationshipService.getRestrictedUsers(userId, PageRequest.of(page, size));
        Page<RestrictedUserResponse> response = restrictions.map(r -> new RestrictedUserResponse(
                r.getRestricted().getId(),
                r.getRestricted().getUsername(),
                r.getRestrictionType(),
                r.getReason(),
                r.getCreatedAt().toString()
        ));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userId}/restricted/ids")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get restricted user IDs", description = "Get list of restricted user IDs")
    public ResponseEntity<List<Long>> getRestrictedUserIds(@PathVariable Long userId) {
        return ResponseEntity.ok(relationshipService.getRestrictedUserIds(userId));
    }

    @PostMapping("/{userId}/restricted/{targetUserId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Restrict a user", description = "Restrict a user's interactions")
    public ResponseEntity<RestrictedUserResponse> restrictUser(
            @PathVariable Long userId,
            @PathVariable Long targetUserId,
            @RequestBody(required = false) RestrictReasonRequest request) {
        String restrictionType = request != null && request.restrictionType() != null
                ? request.restrictionType() : "COMMENT_LIMIT";
        String reason = request != null ? request.reason() : null;
        UserRestriction restriction = relationshipService.restrictUser(userId, targetUserId, restrictionType, reason);
        return ResponseEntity.ok(new RestrictedUserResponse(
                restriction.getRestricted().getId(),
                restriction.getRestricted().getUsername(),
                restriction.getRestrictionType(),
                restriction.getReason(),
                restriction.getCreatedAt().toString()
        ));
    }

    @DeleteMapping("/{userId}/restricted/{targetUserId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Unrestrict a user", description = "Remove restrictions from a user")
    public ResponseEntity<Void> unrestrictUser(
            @PathVariable Long userId,
            @PathVariable Long targetUserId) {
        relationshipService.unrestrictUser(userId, targetUserId);
        return ResponseEntity.noContent().build();
    }

    // ==================== RESPONSE/REQUEST DTOs ====================

    public record AccountVisibilityRequest(Boolean privateAccount) {}
    public record BlockReasonRequest(String reason) {}
    public record RestrictReasonRequest(String restrictionType, String reason) {}

    public record BlockedUserResponse(
            Long userId,
            String username,
            String reason,
            String blockedAt) {}

    public record RestrictedUserResponse(
            Long userId,
            String username,
            String restrictionType,
            String reason,
            String restrictedAt) {}
}

