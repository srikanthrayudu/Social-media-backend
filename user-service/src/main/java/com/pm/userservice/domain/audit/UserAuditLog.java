package com.pm.userservice.domain.audit;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;

/**
 * Audit log entity for tracking user-related changes.
 * Provides compliance and debugging capabilities.
 */
@Entity
@Table(name = "user_audit_log",
    indexes = {
        @Index(name = "idx_user_audit_log_user", columnList = "user_id"),
        @Index(name = "idx_user_audit_log_action", columnList = "action"),
        @Index(name = "idx_user_audit_log_created", columnList = "created_at")
    })
public class UserAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String action; // CREATE, UPDATE, DELETE, LOGIN, BLOCK, RESTRICT, etc.

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType; // USER, SETTINGS, PREFERENCES, BLOCK, RESTRICTION, etc.

    @Column(name = "entity_id")
    private Long entityId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "old_values", columnDefinition = "jsonb")
    private Map<String, Object> oldValues;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "new_values", columnDefinition = "jsonb")
    private Map<String, Object> newValues;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public UserAuditLog() {}

    public UserAuditLog(Long userId, String action, String entityType) {
        this.userId = userId;
        this.action = action;
        this.entityType = entityType;
    }

    public UserAuditLog(Long userId, String action, String entityType, Long entityId,
                        Map<String, Object> oldValues, Map<String, Object> newValues) {
        this.userId = userId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.oldValues = oldValues;
        this.newValues = newValues;
    }

    // Builder pattern for easier construction
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final UserAuditLog log = new UserAuditLog();

        public Builder userId(Long userId) {
            log.userId = userId;
            return this;
        }

        public Builder action(String action) {
            log.action = action;
            return this;
        }

        public Builder entityType(String entityType) {
            log.entityType = entityType;
            return this;
        }

        public Builder entityId(Long entityId) {
            log.entityId = entityId;
            return this;
        }

        public Builder oldValues(Map<String, Object> oldValues) {
            log.oldValues = oldValues;
            return this;
        }

        public Builder newValues(Map<String, Object> newValues) {
            log.newValues = newValues;
            return this;
        }

        public Builder ipAddress(String ipAddress) {
            log.ipAddress = ipAddress;
            return this;
        }

        public Builder userAgent(String userAgent) {
            log.userAgent = userAgent;
            return this;
        }

        public UserAuditLog build() {
            return log;
        }
    }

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

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public Map<String, Object> getOldValues() {
        return oldValues;
    }

    public void setOldValues(Map<String, Object> oldValues) {
        this.oldValues = oldValues;
    }

    public Map<String, Object> getNewValues() {
        return newValues;
    }

    public void setNewValues(Map<String, Object> newValues) {
        this.newValues = newValues;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

