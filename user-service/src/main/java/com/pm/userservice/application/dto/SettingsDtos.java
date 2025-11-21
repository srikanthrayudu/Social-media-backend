package com.pm.userservice.application.dto;

import java.util.List;

public class SettingsDtos {

    // Response DTO
    public static class SettingsResponse {
        private Long userId;
        private AccountSettings accountSettings;
        private PrivacySettings privacySettings;
        private SecuritySettings securitySettings;
        private NotificationSettings notificationSettings;
        private ThemeSettings themeSettings;

        public SettingsResponse() {
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public AccountSettings getAccountSettings() {
            return accountSettings;
        }

        public void setAccountSettings(AccountSettings accountSettings) {
            this.accountSettings = accountSettings;
        }

        public PrivacySettings getPrivacySettings() {
            return privacySettings;
        }

        public void setPrivacySettings(PrivacySettings privacySettings) {
            this.privacySettings = privacySettings;
        }

        public SecuritySettings getSecuritySettings() {
            return securitySettings;
        }

        public void setSecuritySettings(SecuritySettings securitySettings) {
            this.securitySettings = securitySettings;
        }

        public NotificationSettings getNotificationSettings() {
            return notificationSettings;
        }

        public void setNotificationSettings(NotificationSettings notificationSettings) {
            this.notificationSettings = notificationSettings;
        }

        public ThemeSettings getThemeSettings() {
            return themeSettings;
        }

        public void setThemeSettings(ThemeSettings themeSettings) {
            this.themeSettings = themeSettings;
        }
    }

    // Account Settings
    public static class AccountSettings {
        private boolean passwordChangeRequired;

        public AccountSettings() {
        }

        public boolean isPasswordChangeRequired() {
            return passwordChangeRequired;
        }

        public void setPasswordChangeRequired(boolean passwordChangeRequired) {
            this.passwordChangeRequired = passwordChangeRequired;
        }
    }

    // Privacy Settings
    public static class PrivacySettings {
        private boolean privateAccount;
        private CommentSettings commentSettings;
        private MessageSettings messageSettings;
        private StorySettings storySettings;
        private boolean allowReelsRemix;
        private boolean showActivityStatus;
        private List<Long> blockedUserIds;
        private List<Long> restrictedUserIds;
        private String sensitiveContentLevel;

        public PrivacySettings() {
        }

        public boolean isPrivateAccount() {
            return privateAccount;
        }

        public void setPrivateAccount(boolean privateAccount) {
            this.privateAccount = privateAccount;
        }

        public CommentSettings getCommentSettings() {
            return commentSettings;
        }

        public void setCommentSettings(CommentSettings commentSettings) {
            this.commentSettings = commentSettings;
        }

        public MessageSettings getMessageSettings() {
            return messageSettings;
        }

        public void setMessageSettings(MessageSettings messageSettings) {
            this.messageSettings = messageSettings;
        }

        public StorySettings getStorySettings() {
            return storySettings;
        }

        public void setStorySettings(StorySettings storySettings) {
            this.storySettings = storySettings;
        }

        public boolean isAllowReelsRemix() {
            return allowReelsRemix;
        }

        public void setAllowReelsRemix(boolean allowReelsRemix) {
            this.allowReelsRemix = allowReelsRemix;
        }

        public boolean isShowActivityStatus() {
            return showActivityStatus;
        }

        public void setShowActivityStatus(boolean showActivityStatus) {
            this.showActivityStatus = showActivityStatus;
        }

        public List<Long> getBlockedUserIds() {
            return blockedUserIds;
        }

        public void setBlockedUserIds(List<Long> blockedUserIds) {
            this.blockedUserIds = blockedUserIds;
        }

        public List<Long> getRestrictedUserIds() {
            return restrictedUserIds;
        }

        public void setRestrictedUserIds(List<Long> restrictedUserIds) {
            this.restrictedUserIds = restrictedUserIds;
        }

        public String getSensitiveContentLevel() {
            return sensitiveContentLevel;
        }

        public void setSensitiveContentLevel(String sensitiveContentLevel) {
            this.sensitiveContentLevel = sensitiveContentLevel;
        }
    }

    public static class CommentSettings {
        private boolean allowFromEveryone;
        private boolean allowFromFollowing;
        private boolean allowFromFollowers;

        public CommentSettings() {
        }

        public boolean isAllowFromEveryone() {
            return allowFromEveryone;
        }

        public void setAllowFromEveryone(boolean allowFromEveryone) {
            this.allowFromEveryone = allowFromEveryone;
        }

        public boolean isAllowFromFollowing() {
            return allowFromFollowing;
        }

        public void setAllowFromFollowing(boolean allowFromFollowing) {
            this.allowFromFollowing = allowFromFollowing;
        }

        public boolean isAllowFromFollowers() {
            return allowFromFollowers;
        }

        public void setAllowFromFollowers(boolean allowFromFollowers) {
            this.allowFromFollowers = allowFromFollowers;
        }
    }

    public static class MessageSettings {
        private boolean allowMessageRequests;

        public MessageSettings() {
        }

        public boolean isAllowMessageRequests() {
            return allowMessageRequests;
        }

        public void setAllowMessageRequests(boolean allowMessageRequests) {
            this.allowMessageRequests = allowMessageRequests;
        }
    }

    public static class StorySettings {
        private boolean allowSharing;
        private boolean allowReplies;
        private boolean hideFrom;
        private List<Long> hiddenUserIds;

        public StorySettings() {
        }

        public boolean isAllowSharing() {
            return allowSharing;
        }

        public void setAllowSharing(boolean allowSharing) {
            this.allowSharing = allowSharing;
        }

        public boolean isAllowReplies() {
            return allowReplies;
        }

        public void setAllowReplies(boolean allowReplies) {
            this.allowReplies = allowReplies;
        }

        public boolean isHideFrom() {
            return hideFrom;
        }

        public void setHideFrom(boolean hideFrom) {
            this.hideFrom = hideFrom;
        }

        public List<Long> getHiddenUserIds() {
            return hiddenUserIds;
        }

        public void setHiddenUserIds(List<Long> hiddenUserIds) {
            this.hiddenUserIds = hiddenUserIds;
        }
    }

    // Security Settings
    public static class SecuritySettings {
        private boolean twoFactorAuthEnabled;
        private String twoFactorAuthMethod;
        private boolean loginActivityNotifications;
        private boolean emailsFromInstagram;

        public SecuritySettings() {
        }

        public boolean isTwoFactorAuthEnabled() {
            return twoFactorAuthEnabled;
        }

        public void setTwoFactorAuthEnabled(boolean twoFactorAuthEnabled) {
            this.twoFactorAuthEnabled = twoFactorAuthEnabled;
        }

        public String getTwoFactorAuthMethod() {
            return twoFactorAuthMethod;
        }

        public void setTwoFactorAuthMethod(String twoFactorAuthMethod) {
            this.twoFactorAuthMethod = twoFactorAuthMethod;
        }

        public boolean isLoginActivityNotifications() {
            return loginActivityNotifications;
        }

        public void setLoginActivityNotifications(boolean loginActivityNotifications) {
            this.loginActivityNotifications = loginActivityNotifications;
        }

        public boolean isEmailsFromInstagram() {
            return emailsFromInstagram;
        }

        public void setEmailsFromInstagram(boolean emailsFromInstagram) {
            this.emailsFromInstagram = emailsFromInstagram;
        }
    }

    // Notification Settings
    public static class NotificationSettings {
        private PushNotifications pushNotifications;
        private boolean emailNotificationsEnabled;
        private boolean smsNotificationsEnabled;

        public NotificationSettings() {
        }

        public PushNotifications getPushNotifications() {
            return pushNotifications;
        }

        public void setPushNotifications(PushNotifications pushNotifications) {
            this.pushNotifications = pushNotifications;
        }

        public boolean isEmailNotificationsEnabled() {
            return emailNotificationsEnabled;
        }

        public void setEmailNotificationsEnabled(boolean emailNotificationsEnabled) {
            this.emailNotificationsEnabled = emailNotificationsEnabled;
        }

        public boolean isSmsNotificationsEnabled() {
            return smsNotificationsEnabled;
        }

        public void setSmsNotificationsEnabled(boolean smsNotificationsEnabled) {
            this.smsNotificationsEnabled = smsNotificationsEnabled;
        }
    }

    public static class PushNotifications {
        private boolean enabled;
        private boolean notifyOnLikes;
        private boolean notifyOnComments;
        private boolean notifyOnFollows;
        private boolean notifyOnMessages;
        private boolean notifyOnStoryViews;
        private boolean notifyOnMentions;

        public PushNotifications() {
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isNotifyOnLikes() {
            return notifyOnLikes;
        }

        public void setNotifyOnLikes(boolean notifyOnLikes) {
            this.notifyOnLikes = notifyOnLikes;
        }

        public boolean isNotifyOnComments() {
            return notifyOnComments;
        }

        public void setNotifyOnComments(boolean notifyOnComments) {
            this.notifyOnComments = notifyOnComments;
        }

        public boolean isNotifyOnFollows() {
            return notifyOnFollows;
        }

        public void setNotifyOnFollows(boolean notifyOnFollows) {
            this.notifyOnFollows = notifyOnFollows;
        }

        public boolean isNotifyOnMessages() {
            return notifyOnMessages;
        }

        public void setNotifyOnMessages(boolean notifyOnMessages) {
            this.notifyOnMessages = notifyOnMessages;
        }

        public boolean isNotifyOnStoryViews() {
            return notifyOnStoryViews;
        }

        public void setNotifyOnStoryViews(boolean notifyOnStoryViews) {
            this.notifyOnStoryViews = notifyOnStoryViews;
        }

        public boolean isNotifyOnMentions() {
            return notifyOnMentions;
        }

        public void setNotifyOnMentions(boolean notifyOnMentions) {
            this.notifyOnMentions = notifyOnMentions;
        }
    }

    // Theme Settings
    public static class ThemeSettings {
        private String theme;

        public ThemeSettings() {
        }

        public String getTheme() {
            return theme;
        }

        public void setTheme(String theme) {
            this.theme = theme;
        }
    }

    // Update Request DTOs
    public static class UpdateAccountSettingsRequest {
        private boolean passwordChangeRequired;

        public UpdateAccountSettingsRequest() {
        }

        public boolean isPasswordChangeRequired() {
            return passwordChangeRequired;
        }

        public void setPasswordChangeRequired(boolean passwordChangeRequired) {
            this.passwordChangeRequired = passwordChangeRequired;
        }
    }

    public static class UpdatePrivacySettingsRequest {
        private Boolean privateAccount;
        private CommentSettings commentSettings;
        private MessageSettings messageSettings;
        private StorySettings storySettings;
        private Boolean allowReelsRemix;
        private Boolean showActivityStatus;
        private String sensitiveContentLevel;

        public UpdatePrivacySettingsRequest() {
        }

        public Boolean getPrivateAccount() {
            return privateAccount;
        }

        public void setPrivateAccount(Boolean privateAccount) {
            this.privateAccount = privateAccount;
        }

        public CommentSettings getCommentSettings() {
            return commentSettings;
        }

        public void setCommentSettings(CommentSettings commentSettings) {
            this.commentSettings = commentSettings;
        }

        public MessageSettings getMessageSettings() {
            return messageSettings;
        }

        public void setMessageSettings(MessageSettings messageSettings) {
            this.messageSettings = messageSettings;
        }

        public StorySettings getStorySettings() {
            return storySettings;
        }

        public void setStorySettings(StorySettings storySettings) {
            this.storySettings = storySettings;
        }

        public Boolean getAllowReelsRemix() {
            return allowReelsRemix;
        }

        public void setAllowReelsRemix(Boolean allowReelsRemix) {
            this.allowReelsRemix = allowReelsRemix;
        }

        public Boolean getShowActivityStatus() {
            return showActivityStatus;
        }

        public void setShowActivityStatus(Boolean showActivityStatus) {
            this.showActivityStatus = showActivityStatus;
        }

        public String getSensitiveContentLevel() {
            return sensitiveContentLevel;
        }

        public void setSensitiveContentLevel(String sensitiveContentLevel) {
            this.sensitiveContentLevel = sensitiveContentLevel;
        }
    }

    public static class UpdateSecuritySettingsRequest {
        private Boolean twoFactorAuthEnabled;
        private String twoFactorAuthMethod;
        private Boolean loginActivityNotifications;
        private Boolean emailsFromInstagram;

        public UpdateSecuritySettingsRequest() {
        }

        public Boolean getTwoFactorAuthEnabled() {
            return twoFactorAuthEnabled;
        }

        public void setTwoFactorAuthEnabled(Boolean twoFactorAuthEnabled) {
            this.twoFactorAuthEnabled = twoFactorAuthEnabled;
        }

        public String getTwoFactorAuthMethod() {
            return twoFactorAuthMethod;
        }

        public void setTwoFactorAuthMethod(String twoFactorAuthMethod) {
            this.twoFactorAuthMethod = twoFactorAuthMethod;
        }

        public Boolean getLoginActivityNotifications() {
            return loginActivityNotifications;
        }

        public void setLoginActivityNotifications(Boolean loginActivityNotifications) {
            this.loginActivityNotifications = loginActivityNotifications;
        }

        public Boolean getEmailsFromInstagram() {
            return emailsFromInstagram;
        }

        public void setEmailsFromInstagram(Boolean emailsFromInstagram) {
            this.emailsFromInstagram = emailsFromInstagram;
        }
    }

    public static class UpdateNotificationSettingsRequest {
        private PushNotifications pushNotifications;
        private Boolean emailNotificationsEnabled;
        private Boolean smsNotificationsEnabled;

        public UpdateNotificationSettingsRequest() {
        }

        public PushNotifications getPushNotifications() {
            return pushNotifications;
        }

        public void setPushNotifications(PushNotifications pushNotifications) {
            this.pushNotifications = pushNotifications;
        }

        public Boolean getEmailNotificationsEnabled() {
            return emailNotificationsEnabled;
        }

        public void setEmailNotificationsEnabled(Boolean emailNotificationsEnabled) {
            this.emailNotificationsEnabled = emailNotificationsEnabled;
        }

        public Boolean getSmsNotificationsEnabled() {
            return smsNotificationsEnabled;
        }

        public void setSmsNotificationsEnabled(Boolean smsNotificationsEnabled) {
            this.smsNotificationsEnabled = smsNotificationsEnabled;
        }
    }

    public static class UpdateThemeSettingsRequest {
        private String theme;

        public UpdateThemeSettingsRequest() {
        }

        public String getTheme() {
            return theme;
        }

        public void setTheme(String theme) {
            this.theme = theme;
        }
    }

    // Block/Restrict User Request
    public static class BlockUserRequest {
        private Long userIdToBlock;

        public BlockUserRequest() {
        }

        public Long getUserIdToBlock() {
            return userIdToBlock;
        }

        public void setUserIdToBlock(Long userIdToBlock) {
            this.userIdToBlock = userIdToBlock;
        }
    }

    public static class RestrictUserRequest {
        private Long userIdToRestrict;

        public RestrictUserRequest() {
        }

        public Long getUserIdToRestrict() {
            return userIdToRestrict;
        }

        public void setUserIdToRestrict(Long userIdToRestrict) {
            this.userIdToRestrict = userIdToRestrict;
        }
    }
}
