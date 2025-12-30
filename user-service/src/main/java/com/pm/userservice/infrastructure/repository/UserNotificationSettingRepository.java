package com.pm.userservice.infrastructure.repository;

import com.pm.userservice.domain.reference.NotificationType;
import com.pm.userservice.domain.settings.UserNotificationSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for UserNotificationSetting entity - normalized notification settings.
 */
@Repository
public interface UserNotificationSettingRepository extends JpaRepository<UserNotificationSetting, Long> {

    /**
     * Find all notification settings for a user
     */
    List<UserNotificationSetting> findByUser_Id(Long userId);

    /**
     * Find a specific notification setting
     */
    Optional<UserNotificationSetting> findByUser_IdAndNotificationType(Long userId, NotificationType notificationType);

    /**
     * Check if setting exists
     */
    boolean existsByUser_IdAndNotificationType(Long userId, NotificationType notificationType);

    /**
     * Delete all settings for a user
     */
    void deleteByUser_Id(Long userId);

    /**
     * Find all enabled notifications for a user
     */
    @Query("SELECT ns FROM UserNotificationSetting ns WHERE ns.user.id = :userId AND ns.isEnabled = true")
    List<UserNotificationSetting> findEnabledByUserId(@Param("userId") Long userId);

    /**
     * Check if a specific notification type is enabled for a user
     */
    @Query("SELECT CASE WHEN COUNT(ns) > 0 THEN true ELSE false END FROM UserNotificationSetting ns " +
           "WHERE ns.user.id = :userId AND ns.notificationType = :type AND ns.isEnabled = true")
    boolean isNotificationEnabled(@Param("userId") Long userId, @Param("type") NotificationType type);

    /**
     * Update enabled status for a notification type
     */
    @Modifying
    @Query("UPDATE UserNotificationSetting ns SET ns.isEnabled = :enabled WHERE ns.user.id = :userId AND ns.notificationType = :type")
    int updateEnabledStatus(@Param("userId") Long userId, @Param("type") NotificationType type, @Param("enabled") Boolean enabled);

    /**
     * Disable all notifications for a user
     */
    @Modifying
    @Query("UPDATE UserNotificationSetting ns SET ns.isEnabled = false WHERE ns.user.id = :userId")
    int disableAllForUser(@Param("userId") Long userId);

    /**
     * Enable all notifications for a user
     */
    @Modifying
    @Query("UPDATE UserNotificationSetting ns SET ns.isEnabled = true WHERE ns.user.id = :userId")
    int enableAllForUser(@Param("userId") Long userId);

    /**
     * Find settings by notification channel (PUSH, EMAIL, SMS)
     */
    @Query("SELECT ns FROM UserNotificationSetting ns WHERE ns.user.id = :userId AND ns.notificationType IN :types")
    List<UserNotificationSetting> findByUserIdAndNotificationTypes(@Param("userId") Long userId,
                                                                   @Param("types") List<NotificationType> types);
}

