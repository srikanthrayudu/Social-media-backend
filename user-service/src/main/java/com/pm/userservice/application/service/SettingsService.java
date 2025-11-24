package com.pm.userservice.application.service;

import com.pm.userservice.application.dto.SettingsDtos.*;
import com.pm.userservice.domain.settings.UserSettings;
import com.pm.userservice.infrastructure.repository.UserSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
public class SettingsService {

    @Autowired
    private UserSettingsRepository settingsRepository;

    public SettingsResponse getUserSettings(Long userId) {
        UserSettings settings = settingsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultSettingsTransactional(userId));

        return mapToResponse(settings);
    }

    @Transactional
    private UserSettings createDefaultSettingsTransactional(Long userId) {
        // Double-check to avoid race conditions
        return settingsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultSettings(userId));
    }

    @Transactional
    public SettingsResponse updateAccountSettings(Long userId, UpdateAccountSettingsRequest request) {
        UserSettings settings = getOrCreateSettings(userId);
        settings.setPasswordChangeRequired(request.isPasswordChangeRequired());
        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse updatePrivacySettings(Long userId, UpdatePrivacySettingsRequest request) {
        UserSettings settings = getOrCreateSettings(userId);

        if (request.getPrivateAccount() != null) {
            settings.setPrivateAccount(request.getPrivateAccount());
        }

        if (request.getCommentSettings() != null) {
            CommentSettings cs = request.getCommentSettings();
            settings.setAllowCommentsFromEveryone(cs.isAllowFromEveryone());
            settings.setAllowCommentsFromFollowing(cs.isAllowFromFollowing());
            settings.setAllowCommentsFromFollowers(cs.isAllowFromFollowers());
        }

        if (request.getMessageSettings() != null) {
            settings.setAllowMessageRequests(request.getMessageSettings().isAllowMessageRequests());
        }

        if (request.getStorySettings() != null) {
            StorySettings ss = request.getStorySettings();
            settings.setAllowStorySharing(ss.isAllowSharing());
            settings.setAllowStoryReplies(ss.isAllowReplies());
            settings.setHideStoryFrom(ss.isHideFrom());
            if (ss.getHiddenUserIds() != null) {
                settings.setHiddenStoryUserIds(ss.getHiddenUserIds());
            }
        }

        if (request.getAllowReelsRemix() != null) {
            settings.setAllowReelsRemix(request.getAllowReelsRemix());
        }

        if (request.getShowActivityStatus() != null) {
            settings.setShowActivityStatus(request.getShowActivityStatus());
        }

        if (request.getSensitiveContentLevel() != null) {
            settings.setSensitiveContentLevel(request.getSensitiveContentLevel());
        }

        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse updateSecuritySettings(Long userId, UpdateSecuritySettingsRequest request) {
        UserSettings settings = getOrCreateSettings(userId);

        if (request.getTwoFactorAuthEnabled() != null) {
            settings.setTwoFactorAuthEnabled(request.getTwoFactorAuthEnabled());
        }

        if (request.getTwoFactorAuthMethod() != null) {
            settings.setTwoFactorAuthMethod(request.getTwoFactorAuthMethod());
        }

        if (request.getLoginActivityNotifications() != null) {
            settings.setLoginActivityNotifications(request.getLoginActivityNotifications());
        }

        if (request.getEmailsFromInstagram() != null) {
            settings.setEmailsFromInstagram(request.getEmailsFromInstagram());
        }

        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse updateNotificationSettings(Long userId, UpdateNotificationSettingsRequest request) {
        UserSettings settings = getOrCreateSettings(userId);

        if (request.getPushNotifications() != null) {
            PushNotifications pn = request.getPushNotifications();
            settings.setPushNotificationsEnabled(pn.isEnabled());
            settings.setNotifyOnLikes(pn.isNotifyOnLikes());
            settings.setNotifyOnComments(pn.isNotifyOnComments());
            settings.setNotifyOnFollows(pn.isNotifyOnFollows());
            settings.setNotifyOnMessages(pn.isNotifyOnMessages());
            settings.setNotifyOnStoryViews(pn.isNotifyOnStoryViews());
            settings.setNotifyOnMentions(pn.isNotifyOnMentions());
        }

        if (request.getEmailNotificationsEnabled() != null) {
            settings.setEmailNotificationsEnabled(request.getEmailNotificationsEnabled());
        }

        if (request.getSmsNotificationsEnabled() != null) {
            settings.setSmsNotificationsEnabled(request.getSmsNotificationsEnabled());
        }

        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse updateThemeSettings(Long userId, UpdateThemeSettingsRequest request) {
        UserSettings settings = getOrCreateSettings(userId);
        settings.setTheme(request.getTheme());
        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse blockUser(Long userId, Long userIdToBlock) {
        UserSettings settings = getOrCreateSettings(userId);
        if (!settings.getBlockedUserIds().contains(userIdToBlock)) {
            settings.getBlockedUserIds().add(userIdToBlock);
            settings = settingsRepository.save(settings);
        }
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse unblockUser(Long userId, Long userIdToUnblock) {
        UserSettings settings = getOrCreateSettings(userId);
        settings.getBlockedUserIds().remove(userIdToUnblock);
        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse restrictUser(Long userId, Long userIdToRestrict) {
        UserSettings settings = getOrCreateSettings(userId);
        if (!settings.getRestrictedUserIds().contains(userIdToRestrict)) {
            settings.getRestrictedUserIds().add(userIdToRestrict);
            settings = settingsRepository.save(settings);
        }
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse unrestrictUser(Long userId, Long userIdToUnrestrict) {
        UserSettings settings = getOrCreateSettings(userId);
        settings.getRestrictedUserIds().remove(userIdToUnrestrict);
        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    private UserSettings getOrCreateSettings(Long userId) {
        return settingsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultSettings(userId));
    }

    private UserSettings createDefaultSettings(Long userId) {
        UserSettings settings = new UserSettings();
        settings.setUserId(userId);
        settings.setPrivateAccount(false);
        settings.setAllowCommentsFromEveryone(true);
        settings.setAllowCommentsFromFollowing(true);
        settings.setAllowCommentsFromFollowers(true);
        settings.setAllowMessageRequests(true);
        settings.setAllowStorySharing(true);
        settings.setAllowStoryReplies(true);
        settings.setAllowReelsRemix(true);
        settings.setShowActivityStatus(true);
        settings.setTwoFactorAuthEnabled(false);
        settings.setLoginActivityNotifications(true);
        settings.setEmailsFromInstagram(true);
        settings.setSensitiveContentLevel("STANDARD");
        settings.setPushNotificationsEnabled(true);
        settings.setNotifyOnLikes(true);
        settings.setNotifyOnComments(true);
        settings.setNotifyOnFollows(true);
        settings.setNotifyOnMessages(true);
        settings.setNotifyOnStoryViews(false);
        settings.setNotifyOnMentions(true);
        settings.setEmailNotificationsEnabled(true);
        settings.setSmsNotificationsEnabled(false);
        settings.setTheme("LIGHT");
        settings.setBlockedUserIds(new ArrayList<>());
        settings.setRestrictedUserIds(new ArrayList<>());
        settings.setHiddenStoryUserIds(new ArrayList<>());
        return settingsRepository.save(settings);
    }

    private SettingsResponse mapToResponse(UserSettings settings) {
        SettingsResponse response = new SettingsResponse();
        response.setUserId(settings.getUserId());

        // Account Settings
        AccountSettings accountSettings = new AccountSettings();
        accountSettings.setPasswordChangeRequired(settings.isPasswordChangeRequired());
        response.setAccountSettings(accountSettings);

        // Privacy Settings
        PrivacySettings privacySettings = new PrivacySettings();
        privacySettings.setPrivateAccount(settings.isPrivateAccount());

        CommentSettings commentSettings = new CommentSettings();
        commentSettings.setAllowFromEveryone(settings.isAllowCommentsFromEveryone());
        commentSettings.setAllowFromFollowing(settings.isAllowCommentsFromFollowing());
        commentSettings.setAllowFromFollowers(settings.isAllowCommentsFromFollowers());
        privacySettings.setCommentSettings(commentSettings);

        MessageSettings messageSettings = new MessageSettings();
        messageSettings.setAllowMessageRequests(settings.isAllowMessageRequests());
        privacySettings.setMessageSettings(messageSettings);

        StorySettings storySettings = new StorySettings();
        storySettings.setAllowSharing(settings.isAllowStorySharing());
        storySettings.setAllowReplies(settings.isAllowStoryReplies());
        storySettings.setHideFrom(settings.isHideStoryFrom());
        storySettings.setHiddenUserIds(settings.getHiddenStoryUserIds());
        privacySettings.setStorySettings(storySettings);

        privacySettings.setAllowReelsRemix(settings.isAllowReelsRemix());
        privacySettings.setShowActivityStatus(settings.isShowActivityStatus());
        privacySettings.setBlockedUserIds(settings.getBlockedUserIds());
        privacySettings.setRestrictedUserIds(settings.getRestrictedUserIds());
        privacySettings.setSensitiveContentLevel(settings.getSensitiveContentLevel());
        response.setPrivacySettings(privacySettings);

        // Security Settings
        SecuritySettings securitySettings = new SecuritySettings();
        securitySettings.setTwoFactorAuthEnabled(settings.isTwoFactorAuthEnabled());
        securitySettings.setTwoFactorAuthMethod(settings.getTwoFactorAuthMethod());
        securitySettings.setLoginActivityNotifications(settings.isLoginActivityNotifications());
        securitySettings.setEmailsFromInstagram(settings.isEmailsFromInstagram());
        response.setSecuritySettings(securitySettings);

        // Notification Settings
        NotificationSettings notificationSettings = new NotificationSettings();
        PushNotifications pushNotifications = new PushNotifications();
        pushNotifications.setEnabled(settings.isPushNotificationsEnabled());
        pushNotifications.setNotifyOnLikes(settings.isNotifyOnLikes());
        pushNotifications.setNotifyOnComments(settings.isNotifyOnComments());
        pushNotifications.setNotifyOnFollows(settings.isNotifyOnFollows());
        pushNotifications.setNotifyOnMessages(settings.isNotifyOnMessages());
        pushNotifications.setNotifyOnStoryViews(settings.isNotifyOnStoryViews());
        pushNotifications.setNotifyOnMentions(settings.isNotifyOnMentions());
        notificationSettings.setPushNotifications(pushNotifications);
        notificationSettings.setEmailNotificationsEnabled(settings.isEmailNotificationsEnabled());
        notificationSettings.setSmsNotificationsEnabled(settings.isSmsNotificationsEnabled());
        response.setNotificationSettings(notificationSettings);

        // Theme Settings
        ThemeSettings themeSettings = new ThemeSettings();
        themeSettings.setTheme(settings.getTheme());
        response.setThemeSettings(themeSettings);

        return response;
    }
}
