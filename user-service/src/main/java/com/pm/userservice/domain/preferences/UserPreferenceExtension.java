package com.pm.userservice.domain.preferences;

import com.pm.userservice.domain.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Normalized user preference extensions table.
 * Replaces otherSettingsJson LOB with structured key-value storage.
 */
@Entity
@Table(name = "user_preference_extensions",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "setting_key"}),
    indexes = {
        @Index(name = "idx_user_preference_ext_user", columnList = "user_id"),
        @Index(name = "idx_user_preference_ext_key", columnList = "setting_key")
    })
public class UserPreferenceExtension {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "setting_key", nullable = false, length = 100)
    private String settingKey;

    @Column(name = "setting_value", columnDefinition = "TEXT")
    private String settingValue;

    @Column(name = "value_type", length = 20)
    private String valueType = "STRING"; // STRING, INT, BOOLEAN, JSON

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserPreferenceExtension() {}

    public UserPreferenceExtension(User user, String settingKey, String settingValue) {
        this.user = user;
        this.settingKey = settingKey;
        this.settingValue = settingValue;
    }

    public UserPreferenceExtension(User user, String settingKey, String settingValue, String valueType) {
        this.user = user;
        this.settingKey = settingKey;
        this.settingValue = settingValue;
        this.valueType = valueType;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getSettingKey() {
        return settingKey;
    }

    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

    public String getSettingValue() {
        return settingValue;
    }

    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }

    public String getValueType() {
        return valueType;
    }

    public void setValueType(String valueType) {
        this.valueType = valueType;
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

    // Utility methods for typed access
    public Integer getAsInteger() {
        return settingValue != null ? Integer.parseInt(settingValue) : null;
    }

    public Boolean getAsBoolean() {
        return settingValue != null ? Boolean.parseBoolean(settingValue) : null;
    }

    public Long getAsLong() {
        return settingValue != null ? Long.parseLong(settingValue) : null;
    }
}

