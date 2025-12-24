package com.pm.userservice.application.dto;

import java.util.List;

public class SettingsDtos {

    // Response DTO
    public record SettingsResponse(
            Long userId,
            AccountSettings accountSettings,
            PrivacySettings privacySettings,
            SecuritySettings securitySettings,
            NotificationSettings notificationSettings,
            ThemeSettings themeSettings) {
    }

    // Account Settings
    public record AccountSettings(boolean passwordChangeRequired) {
    }

    // Privacy Settings
    public record PrivacySettings(
            boolean privateAccount,
            CommentSettings commentSettings,
            MessageSettings messageSettings,
            StorySettings storySettings,
            boolean allowReelsRemix,
            boolean showActivityStatus,
            List<Long> blockedUserIds,
            List<Long> restrictedUserIds,
            String sensitiveContentLevel) {
    }

    public record CommentSettings(
            boolean allowFromEveryone,
            boolean allowFromFollowing,
            boolean allowFromFollowers) {
    }

    public record MessageSettings(boolean allowMessageRequests) {
    }

    public record StorySettings(
            boolean allowSharing,
            boolean allowReplies,
            boolean hideFrom,
            List<Long> hiddenUserIds) {
    }

    // Security Settings
    public record SecuritySettings(
            boolean twoFactorAuthEnabled,
            String twoFactorAuthMethod,
            boolean loginActivityNotifications,
            boolean emailsFromInstagram) {
    }

    // Notification Settings
    public record NotificationSettings(
            PushNotifications pushNotifications,
            boolean emailNotificationsEnabled,
            boolean smsNotificationsEnabled) {
    }

    public record PushNotifications(
            boolean enabled,
            boolean notifyOnLikes,
            boolean notifyOnComments,
            boolean notifyOnFollows,
            boolean notifyOnMessages,
            boolean notifyOnStoryViews,
            boolean notifyOnMentions) {
    }

    // Theme Settings
    public record ThemeSettings(String theme) {
    }

    // Update Request DTOs
    public record UpdateAccountSettingsRequest(boolean passwordChangeRequired) {
    }

    public record UpdatePrivacySettingsRequest(
            Boolean privateAccount,
            CommentSettings commentSettings,
            MessageSettings messageSettings,
            StorySettings storySettings,
            Boolean allowReelsRemix,
            Boolean showActivityStatus,
            String sensitiveContentLevel) {
    }

    public record UpdateSecuritySettingsRequest(
            Boolean twoFactorAuthEnabled,
            String twoFactorAuthMethod,
            Boolean loginActivityNotifications,
            Boolean emailsFromInstagram) {
    }

    public record UpdateNotificationSettingsRequest(
            PushNotifications pushNotifications,
            Boolean emailNotificationsEnabled,
            Boolean smsNotificationsEnabled) {
    }

    public record UpdateThemeSettingsRequest(String theme) {
    }

    // Block/Restrict User Request
    public record BlockUserRequest(Long userIdToBlock) {
    }

    public record RestrictUserRequest(Long userIdToRestrict) {
    }
}
