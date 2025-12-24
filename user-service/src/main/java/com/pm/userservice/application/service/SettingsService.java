package com.pm.userservice.application.service;

import com.pm.userservice.application.dto.SettingsDtos.*;
import com.pm.userservice.domain.settings.UserSettings;
import com.pm.userservice.infrastructure.repository.UserSettingsRepository;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
@Observed(name = "settings.service")
public class SettingsService {

    private final UserSettingsRepository settingsRepository;

    public SettingsService(UserSettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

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
        settings.setPasswordChangeRequired(request.passwordChangeRequired());
        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse updatePrivacySettings(Long userId, UpdatePrivacySettingsRequest request) {
        UserSettings settings = getOrCreateSettings(userId);

        if (request.privateAccount() != null) {
            settings.setPrivateAccount(request.privateAccount());
        }

        if (request.commentSettings() != null) {
            CommentSettings cs = request.commentSettings();
            settings.setAllowCommentsFromEveryone(cs.allowFromEveryone());
            settings.setAllowCommentsFromFollowing(cs.allowFromFollowing());
            settings.setAllowCommentsFromFollowers(cs.allowFromFollowers());
        }

        if (request.messageSettings() != null) {
            settings.setAllowMessageRequests(request.messageSettings().allowMessageRequests());
        }

        if (request.storySettings() != null) {
            StorySettings ss = request.storySettings();
            settings.setAllowStorySharing(ss.allowSharing());
            settings.setAllowStoryReplies(ss.allowReplies());
            settings.setHideStoryFrom(ss.hideFrom());
            if (ss.hiddenUserIds() != null) {
                settings.setHiddenStoryUserIds(ss.hiddenUserIds());
            }
        }

        if (request.allowReelsRemix() != null) {
            settings.setAllowReelsRemix(request.allowReelsRemix());
        }

        if (request.showActivityStatus() != null) {
            settings.setShowActivityStatus(request.showActivityStatus());
        }

        if (request.sensitiveContentLevel() != null) {
            settings.setSensitiveContentLevel(request.sensitiveContentLevel());
        }

        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse updateSecuritySettings(Long userId, UpdateSecuritySettingsRequest request) {
        UserSettings settings = getOrCreateSettings(userId);

        if (request.twoFactorAuthEnabled() != null) {
            settings.setTwoFactorAuthEnabled(request.twoFactorAuthEnabled());
        }

        if (request.twoFactorAuthMethod() != null) {
            settings.setTwoFactorAuthMethod(request.twoFactorAuthMethod());
        }

        if (request.loginActivityNotifications() != null) {
            settings.setLoginActivityNotifications(request.loginActivityNotifications());
        }

        if (request.emailsFromInstagram() != null) {
            settings.setEmailsFromInstagram(request.emailsFromInstagram());
        }

        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse updateNotificationSettings(Long userId, UpdateNotificationSettingsRequest request) {
        UserSettings settings = getOrCreateSettings(userId);

        if (request.pushNotifications() != null) {
            PushNotifications pn = request.pushNotifications();
            settings.setPushNotificationsEnabled(pn.enabled());
            settings.setNotifyOnLikes(pn.notifyOnLikes());
            settings.setNotifyOnComments(pn.notifyOnComments());
            settings.setNotifyOnFollows(pn.notifyOnFollows());
            settings.setNotifyOnMessages(pn.notifyOnMessages());
            settings.setNotifyOnStoryViews(pn.notifyOnStoryViews());
            settings.setNotifyOnMentions(pn.notifyOnMentions());
        }

        if (request.emailNotificationsEnabled() != null) {
            settings.setEmailNotificationsEnabled(request.emailNotificationsEnabled());
        }

        if (request.smsNotificationsEnabled() != null) {
            settings.setSmsNotificationsEnabled(request.smsNotificationsEnabled());
        }

        settings = settingsRepository.save(settings);
        return mapToResponse(settings);
    }

    @Transactional
    public SettingsResponse updateThemeSettings(Long userId, UpdateThemeSettingsRequest request) {
        UserSettings settings = getOrCreateSettings(userId);
        settings.setTheme(request.theme());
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
        return new SettingsResponse(
                settings.getUserId(),
                new AccountSettings(settings.isPasswordChangeRequired()),
                new PrivacySettings(
                        settings.isPrivateAccount(),
                        new CommentSettings(
                                settings.isAllowCommentsFromEveryone(),
                                settings.isAllowCommentsFromFollowing(),
                                settings.isAllowCommentsFromFollowers()),
                        new MessageSettings(settings.isAllowMessageRequests()),
                        new StorySettings(
                                settings.isAllowStorySharing(),
                                settings.isAllowStoryReplies(),
                                settings.isHideStoryFrom(),
                                settings.getHiddenStoryUserIds()),
                        settings.isAllowReelsRemix(),
                        settings.isShowActivityStatus(),
                        settings.getBlockedUserIds(),
                        settings.getRestrictedUserIds(),
                        settings.getSensitiveContentLevel()),
                new SecuritySettings(
                        settings.isTwoFactorAuthEnabled(),
                        settings.getTwoFactorAuthMethod(),
                        settings.isLoginActivityNotifications(),
                        settings.isEmailsFromInstagram()),
                new NotificationSettings(
                        new PushNotifications(
                                settings.isPushNotificationsEnabled(),
                                settings.isNotifyOnLikes(),
                                settings.isNotifyOnComments(),
                                settings.isNotifyOnFollows(),
                                settings.isNotifyOnMessages(),
                                settings.isNotifyOnStoryViews(),
                                settings.isNotifyOnMentions()),
                        settings.isEmailNotificationsEnabled(),
                        settings.isSmsNotificationsEnabled()),
                new ThemeSettings(settings.getTheme()));
    }
}
