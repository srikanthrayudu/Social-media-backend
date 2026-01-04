package com.pm.userservice.domain.notification;

import com.pm.userservice.application.dto.SettingsDtos.*;
import com.pm.userservice.application.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Notification Settings Controller
 *
 * Manages all notification-related settings including:
 * - Push notifications
 * - Email notifications
 * - SMS notifications
 */
@RestController
@RequestMapping("/api/v1/users/notification")
@Tag(name = "Notification Settings", description = "User notification preferences management")
public class NotificationSettingsController {

    private final SettingsService settingsService;

    public NotificationSettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get notification settings", description = "Get all notification settings for a user")
    public ResponseEntity<NotificationSettings> getNotificationSettings(@PathVariable Long userId) {
        SettingsResponse settings = settingsService.getUserSettings(userId);
        return ResponseEntity.ok(settings.notificationSettings());
    }

    @PutMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update notification settings", description = "Update notification preferences")
    public ResponseEntity<NotificationSettings> updateNotificationSettings(
            @PathVariable Long userId,
            @RequestBody UpdateNotificationSettingsRequest request) {
        SettingsResponse settings = settingsService.updateNotificationSettings(userId, request);
        return ResponseEntity.ok(settings.notificationSettings());
    }

    @PutMapping("/{userId}/push")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update push notification settings", description = "Update push notification preferences")
    public ResponseEntity<NotificationSettings> updatePushNotifications(
            @PathVariable Long userId,
            @RequestBody PushNotifications pushNotifications) {
        UpdateNotificationSettingsRequest request = new UpdateNotificationSettingsRequest(
                pushNotifications, null, null);
        SettingsResponse settings = settingsService.updateNotificationSettings(userId, request);
        return ResponseEntity.ok(settings.notificationSettings());
    }

    @PutMapping("/{userId}/email")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Toggle email notifications", description = "Enable or disable email notifications")
    public ResponseEntity<NotificationSettings> updateEmailNotifications(
            @PathVariable Long userId,
            @RequestBody EmailNotificationRequest request) {
        UpdateNotificationSettingsRequest updateRequest = new UpdateNotificationSettingsRequest(
                null, request.enabled(), null);
        SettingsResponse settings = settingsService.updateNotificationSettings(userId, updateRequest);
        return ResponseEntity.ok(settings.notificationSettings());
    }

    @PutMapping("/{userId}/sms")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Toggle SMS notifications", description = "Enable or disable SMS notifications")
    public ResponseEntity<NotificationSettings> updateSmsNotifications(
            @PathVariable Long userId,
            @RequestBody SmsNotificationRequest request) {
        UpdateNotificationSettingsRequest updateRequest = new UpdateNotificationSettingsRequest(
                null, null, request.enabled());
        SettingsResponse settings = settingsService.updateNotificationSettings(userId, updateRequest);
        return ResponseEntity.ok(settings.notificationSettings());
    }

    // Request DTOs
    public record EmailNotificationRequest(Boolean enabled) {}
    public record SmsNotificationRequest(Boolean enabled) {}
}

