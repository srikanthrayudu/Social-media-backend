package com.pm.userservice.application.service;

import com.pm.userservice.domain.audit.UserAuditLog;
import com.pm.userservice.infrastructure.repository.UserAuditLogRepository;
import io.micrometer.observation.annotation.Observed;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * Service for managing user audit logs.
 * Provides audit trail for compliance and debugging.
 */
@Service
@Observed(name = "user.audit.service")
public class UserAuditService {

    private final UserAuditLogRepository auditLogRepository;

    // Audit action constants
    public static final String ACTION_CREATE = "CREATE";
    public static final String ACTION_UPDATE = "UPDATE";
    public static final String ACTION_DELETE = "DELETE";
    public static final String ACTION_LOGIN = "LOGIN";
    public static final String ACTION_LOGOUT = "LOGOUT";
    public static final String ACTION_PASSWORD_CHANGE = "PASSWORD_CHANGE";
    public static final String ACTION_BLOCK = "BLOCK";
    public static final String ACTION_UNBLOCK = "UNBLOCK";
    public static final String ACTION_RESTRICT = "RESTRICT";
    public static final String ACTION_UNRESTRICT = "UNRESTRICT";
    public static final String ACTION_SETTINGS_UPDATE = "SETTINGS_UPDATE";
    public static final String ACTION_PREFERENCES_UPDATE = "PREFERENCES_UPDATE";

    // Entity type constants
    public static final String ENTITY_USER = "USER";
    public static final String ENTITY_SETTINGS = "SETTINGS";
    public static final String ENTITY_PREFERENCES = "PREFERENCES";
    public static final String ENTITY_BLOCK = "BLOCK";
    public static final String ENTITY_RESTRICTION = "RESTRICTION";
    public static final String ENTITY_STORY_HIDDEN = "STORY_HIDDEN";

    public UserAuditService(UserAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Log an audit event asynchronously
     */
    @Async
    @Transactional
    public void logAsync(Long userId, String action, String entityType, Long entityId,
                         Map<String, Object> oldValues, Map<String, Object> newValues,
                         String ipAddress, String userAgent) {
        log(userId, action, entityType, entityId, oldValues, newValues, ipAddress, userAgent);
    }

    /**
     * Log an audit event synchronously
     */
    @Transactional
    public UserAuditLog log(Long userId, String action, String entityType, Long entityId,
                           Map<String, Object> oldValues, Map<String, Object> newValues,
                           String ipAddress, String userAgent) {
        UserAuditLog log = UserAuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .oldValues(oldValues)
                .newValues(newValues)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();

        return auditLogRepository.save(log);
    }

    /**
     * Simple logging without old/new values
     */
    @Transactional
    public UserAuditLog log(Long userId, String action, String entityType) {
        return log(userId, action, entityType, null, null, null, null, null);
    }

    /**
     * Get audit logs for a user
     */
    @Transactional(readOnly = true)
    public Page<UserAuditLog> getAuditLogs(Long userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable);
    }

    /**
     * Get recent audit logs for a user
     */
    @Transactional(readOnly = true)
    public List<UserAuditLog> getRecentLogs(Long userId, int limit) {
        return auditLogRepository.findRecentByUserId(userId, PageRequest.of(0, limit));
    }

    /**
     * Get login history for a user
     */
    @Transactional(readOnly = true)
    public List<UserAuditLog> getLoginHistory(Long userId, int limit) {
        return auditLogRepository.findLoginHistory(userId, PageRequest.of(0, limit));
    }

    /**
     * Get audit logs within a date range
     */
    @Transactional(readOnly = true)
    public List<UserAuditLog> getLogsByDateRange(Long userId, Instant startDate, Instant endDate) {
        return auditLogRepository.findByUserIdAndDateRange(userId, startDate, endDate);
    }

    /**
     * Get audit logs for a specific entity
     */
    @Transactional(readOnly = true)
    public List<UserAuditLog> getLogsByEntity(String entityType, Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    /**
     * Get action counts for a user
     */
    @Transactional(readOnly = true)
    public List<Object[]> getActionCounts(Long userId) {
        return auditLogRepository.countActionsByUserId(userId);
    }

    /**
     * Clean up old audit logs (for data retention policy)
     */
    @Transactional
    public void deleteOldLogs(int daysToRetain) {
        Instant cutoffDate = Instant.now().minus(daysToRetain, ChronoUnit.DAYS);
        auditLogRepository.deleteOlderThan(cutoffDate);
    }
}

