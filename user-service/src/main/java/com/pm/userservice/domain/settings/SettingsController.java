package com.pm.userservice.domain.settings;

import com.pm.userservice.application.dto.SettingsDtos.*;
import com.pm.userservice.application.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/settings/{userId}")
@Tag(name = "Settings", description = "User settings management APIs")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    @Operation(summary = "Get user settings", description = "Retrieve all settings for a user")
    public ResponseEntity<SettingsResponse> getUserSettings(@PathVariable Long userId) {
        return ResponseEntity.ok(settingsService.getUserSettings(userId));
    }

    @PutMapping("/account")
    @Operation(summary = "Update account settings", description = "Update account-related settings")
    public ResponseEntity<SettingsResponse> updateAccountSettings(
            @PathVariable Long userId,
            @RequestBody UpdateAccountSettingsRequest request) {
        return ResponseEntity.ok(settingsService.updateAccountSettings(userId, request));
    }

    @PutMapping("/privacy")
    @Operation(summary = "Update privacy settings", description = "Update privacy-related settings")
    public ResponseEntity<SettingsResponse> updatePrivacySettings(
            @PathVariable Long userId,
            @RequestBody UpdatePrivacySettingsRequest request) {
        return ResponseEntity.ok(settingsService.updatePrivacySettings(userId, request));
    }

    @PutMapping("/security")
    @Operation(summary = "Update security settings", description = "Update security-related settings")
    public ResponseEntity<SettingsResponse> updateSecuritySettings(
            @PathVariable Long userId,
            @RequestBody UpdateSecuritySettingsRequest request) {
        return ResponseEntity.ok(settingsService.updateSecuritySettings(userId, request));
    }

    @PutMapping("/notifications")
    @Operation(summary = "Update notification settings", description = "Update notification preferences")
    public ResponseEntity<SettingsResponse> updateNotificationSettings(
            @PathVariable Long userId,
            @RequestBody UpdateNotificationSettingsRequest request) {
        return ResponseEntity.ok(settingsService.updateNotificationSettings(userId, request));
    }

    @PutMapping("/theme")
    @Operation(summary = "Update theme settings", description = "Update theme preferences")
    public ResponseEntity<SettingsResponse> updateThemeSettings(
            @PathVariable Long userId,
            @RequestBody UpdateThemeSettingsRequest request) {
        return ResponseEntity.ok(settingsService.updateThemeSettings(userId, request));
    }

    @PostMapping("/privacy/block")
    @Operation(summary = "Block user", description = "Add a user to the blocked list")
    public ResponseEntity<SettingsResponse> blockUser(
            @PathVariable Long userId,
            @RequestBody BlockUserRequest request) {
        return ResponseEntity.ok(settingsService.blockUser(userId, request.userIdToBlock()));
    }

    @DeleteMapping("/privacy/block/{userIdToUnblock}")
    @Operation(summary = "Unblock user", description = "Remove a user from the blocked list")
    public ResponseEntity<SettingsResponse> unblockUser(
            @PathVariable Long userId,
            @PathVariable Long userIdToUnblock) {
        return ResponseEntity.ok(settingsService.unblockUser(userId, userIdToUnblock));
    }

    @PostMapping("/privacy/restrict")
    @Operation(summary = "Restrict user", description = "Add a user to the restricted list")
    public ResponseEntity<SettingsResponse> restrictUser(
            @PathVariable Long userId,
            @RequestBody RestrictUserRequest request) {
        return ResponseEntity.ok(settingsService.restrictUser(userId, request.userIdToRestrict()));
    }

    @DeleteMapping("/privacy/restrict/{userIdToUnrestrict}")
    @Operation(summary = "Unrestrict user", description = "Remove a user from the restricted list")
    public ResponseEntity<SettingsResponse> unrestrictUser(
            @PathVariable Long userId,
            @PathVariable Long userIdToUnrestrict) {
        return ResponseEntity.ok(settingsService.unrestrictUser(userId, userIdToUnrestrict));
    }
}
