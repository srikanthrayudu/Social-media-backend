package com.pm.userservice.domain.settings;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_settings")
public class UserSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    // Account Settings
    @Column(nullable = false)
    private boolean passwordChangeRequired = false;

    // Privacy Settings
    @Column(nullable = false)
    private boolean privateAccount = false;

    @Column(nullable = false)
    private boolean allowCommentsFromEveryone = true;

    @Column(nullable = false)
    private boolean allowCommentsFromFollowing = true;

    @Column(nullable = false)
    private boolean allowCommentsFromFollowers = true;

    @Column(nullable = false)
    private boolean allowMessageRequests = true;

    @Column(nullable = false)
    private boolean allowStorySharing = true;

    @Column(nullable = false)
    private boolean allowStoryReplies = true;

    @Column(nullable = false)
    private boolean hideStoryFrom = false;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<Long> hiddenStoryUserIds = new ArrayList<>();

    @Column(nullable = false)
    private boolean allowReelsRemix = true;

    @Column(nullable = false)
    private boolean showActivityStatus = true;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<Long> blockedUserIds = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<Long> restrictedUserIds = new ArrayList<>();

    // Security Settings
    @Column(nullable = false)
    private boolean twoFactorAuthEnabled = false;

    @Column
    private String twoFactorAuthMethod; // SMS, EMAIL, AUTHENTICATOR_APP

    @Column(nullable = false)
    private boolean loginActivityNotifications = true;

    @Column(nullable = false)
    private boolean emailsFromInstagram = true;

    // Sensitive Content Settings
    @Column(nullable = false)
    private String sensitiveContentLevel = "STANDARD"; // LESS, STANDARD, MORE

    // Notification Settings
    @Column(nullable = false)
    private boolean pushNotificationsEnabled = true;

    @Column(nullable = false)
    private boolean notifyOnLikes = true;

    @Column(nullable = false)
    private boolean notifyOnComments = true;

    @Column(nullable = false)
    private boolean notifyOnFollows = true;

    @Column(nullable = false)
    private boolean notifyOnMessages = true;

    @Column(nullable = false)
    private boolean notifyOnStoryViews = false;

    @Column(nullable = false)
    private boolean notifyOnMentions = true;

    @Column(nullable = false)
    private boolean emailNotificationsEnabled = true;

    @Column(nullable = false)
    private boolean smsNotificationsEnabled = false;

    // Theme Settings
    @Column(nullable = false)
    private String theme = "LIGHT"; // LIGHT, DARK, AUTO

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public boolean isPasswordChangeRequired() {
        return passwordChangeRequired;
    }

    public void setPasswordChangeRequired(boolean passwordChangeRequired) {
        this.passwordChangeRequired = passwordChangeRequired;
    }

    public boolean isPrivateAccount() {
        return privateAccount;
    }

    public void setPrivateAccount(boolean privateAccount) {
        this.privateAccount = privateAccount;
    }

    public boolean isAllowCommentsFromEveryone() {
        return allowCommentsFromEveryone;
    }

    public void setAllowCommentsFromEveryone(boolean allowCommentsFromEveryone) {
        this.allowCommentsFromEveryone = allowCommentsFromEveryone;
    }

    public boolean isAllowCommentsFromFollowing() {
        return allowCommentsFromFollowing;
    }

    public void setAllowCommentsFromFollowing(boolean allowCommentsFromFollowing) {
        this.allowCommentsFromFollowing = allowCommentsFromFollowing;
    }

    public boolean isAllowCommentsFromFollowers() {
        return allowCommentsFromFollowers;
    }

    public void setAllowCommentsFromFollowers(boolean allowCommentsFromFollowers) {
        this.allowCommentsFromFollowers = allowCommentsFromFollowers;
    }

    public boolean isAllowMessageRequests() {
        return allowMessageRequests;
    }

    public void setAllowMessageRequests(boolean allowMessageRequests) {
        this.allowMessageRequests = allowMessageRequests;
    }

    public boolean isAllowStorySharing() {
        return allowStorySharing;
    }

    public void setAllowStorySharing(boolean allowStorySharing) {
        this.allowStorySharing = allowStorySharing;
    }

    public boolean isAllowStoryReplies() {
        return allowStoryReplies;
    }

    public void setAllowStoryReplies(boolean allowStoryReplies) {
        this.allowStoryReplies = allowStoryReplies;
    }

    public boolean isHideStoryFrom() {
        return hideStoryFrom;
    }

    public void setHideStoryFrom(boolean hideStoryFrom) {
        this.hideStoryFrom = hideStoryFrom;
    }

    public List<Long> getHiddenStoryUserIds() {
        return hiddenStoryUserIds;
    }

    public void setHiddenStoryUserIds(List<Long> hiddenStoryUserIds) {
        this.hiddenStoryUserIds = hiddenStoryUserIds;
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

    public String getSensitiveContentLevel() {
        return sensitiveContentLevel;
    }

    public void setSensitiveContentLevel(String sensitiveContentLevel) {
        this.sensitiveContentLevel = sensitiveContentLevel;
    }

    public boolean isPushNotificationsEnabled() {
        return pushNotificationsEnabled;
    }

    public void setPushNotificationsEnabled(boolean pushNotificationsEnabled) {
        this.pushNotificationsEnabled = pushNotificationsEnabled;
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

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
