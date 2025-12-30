package com.pm.userservice.infrastructure.repository;

import com.pm.userservice.domain.audit.UserAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Repository for UserAuditLog entity - user activity audit trail.
 */
@Repository
public interface UserAuditLogRepository extends JpaRepository<UserAuditLog, Long> {

    /**
     * Find all audit logs for a user (paginated)
     */
    Page<UserAuditLog> findByUserId(Long userId, Pageable pageable);

    /**
     * Find audit logs by user and action
     */
    List<UserAuditLog> findByUserIdAndAction(Long userId, String action);

    /**
     * Find audit logs by user and entity type
     */
    List<UserAuditLog> findByUserIdAndEntityType(Long userId, String entityType);

    /**
     * Find audit logs within a date range
     */
    @Query("SELECT al FROM UserAuditLog al WHERE al.userId = :userId " +
           "AND al.createdAt >= :startDate AND al.createdAt <= :endDate ORDER BY al.createdAt DESC")
    List<UserAuditLog> findByUserIdAndDateRange(@Param("userId") Long userId,
                                                 @Param("startDate") Instant startDate,
                                                 @Param("endDate") Instant endDate);

    /**
     * Find recent audit logs for a user
     */
    @Query("SELECT al FROM UserAuditLog al WHERE al.userId = :userId ORDER BY al.createdAt DESC")
    List<UserAuditLog> findRecentByUserId(@Param("userId") Long userId, Pageable pageable);

    /**
     * Find audit logs by action across all users (for admin)
     */
    Page<UserAuditLog> findByAction(String action, Pageable pageable);

    /**
     * Find audit logs by entity
     */
    List<UserAuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId);

    /**
     * Count actions by type for a user
     */
    @Query("SELECT al.action, COUNT(al) FROM UserAuditLog al WHERE al.userId = :userId " +
           "GROUP BY al.action")
    List<Object[]> countActionsByUserId(@Param("userId") Long userId);

    /**
     * Find login activity for a user
     */
    @Query("SELECT al FROM UserAuditLog al WHERE al.userId = :userId AND al.action = 'LOGIN' " +
           "ORDER BY al.createdAt DESC")
    List<UserAuditLog> findLoginHistory(@Param("userId") Long userId, Pageable pageable);

    /**
     * Delete old audit logs (for data retention policy)
     */
    @Query("DELETE FROM UserAuditLog al WHERE al.createdAt < :cutoffDate")
    void deleteOlderThan(@Param("cutoffDate") Instant cutoffDate);

    /**
     * Find suspicious activity (multiple failed logins, etc.)
     */
    @Query("SELECT al FROM UserAuditLog al WHERE al.action = :action " +
           "AND al.createdAt >= :since GROUP BY al.userId, al.id HAVING COUNT(*) >= :threshold")
    List<UserAuditLog> findSuspiciousActivity(@Param("action") String action,
                                               @Param("since") Instant since,
                                               @Param("threshold") long threshold);
}

