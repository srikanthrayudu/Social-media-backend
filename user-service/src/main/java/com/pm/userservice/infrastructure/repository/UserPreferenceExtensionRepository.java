package com.pm.userservice.infrastructure.repository;

import com.pm.userservice.domain.preferences.UserPreferenceExtension;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for UserPreferenceExtension entity - normalized extensible preferences.
 */
@Repository
public interface UserPreferenceExtensionRepository extends JpaRepository<UserPreferenceExtension, Long> {

    /**
     * Find all preference extensions for a user
     */
    List<UserPreferenceExtension> findByUser_Id(Long userId);

    /**
     * Find a specific preference extension
     */
    Optional<UserPreferenceExtension> findByUser_IdAndSettingKey(Long userId, String settingKey);

    /**
     * Check if setting exists
     */
    boolean existsByUser_IdAndSettingKey(Long userId, String settingKey);

    /**
     * Delete all extensions for a user
     */
    void deleteByUser_Id(Long userId);

    /**
     * Delete a specific extension
     */
    void deleteByUser_IdAndSettingKey(Long userId, String settingKey);

    /**
     * Find extensions by value type
     */
    List<UserPreferenceExtension> findByUser_IdAndValueType(Long userId, String valueType);

    /**
     * Get value for a specific setting key
     */
    @Query("SELECT pe.settingValue FROM UserPreferenceExtension pe WHERE pe.user.id = :userId AND pe.settingKey = :key")
    Optional<String> findValueByUserIdAndKey(@Param("userId") Long userId, @Param("key") String key);

    /**
     * Update value for a setting
     */
    @Modifying
    @Query("UPDATE UserPreferenceExtension pe SET pe.settingValue = :value WHERE pe.user.id = :userId AND pe.settingKey = :key")
    int updateValue(@Param("userId") Long userId, @Param("key") String key, @Param("value") String value);

    /**
     * Find all settings matching a key pattern
     */
    @Query("SELECT pe FROM UserPreferenceExtension pe WHERE pe.user.id = :userId AND pe.settingKey LIKE :pattern")
    List<UserPreferenceExtension> findByUserIdAndKeyPattern(@Param("userId") Long userId, @Param("pattern") String pattern);

    /**
     * Count extensions for a user
     */
    long countByUser_Id(Long userId);
}

