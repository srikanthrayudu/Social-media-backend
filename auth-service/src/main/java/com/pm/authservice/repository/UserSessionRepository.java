package com.pm.authservice.repository;

import com.pm.authservice.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    Optional<UserSession> findByTokenHash(String tokenHash);

    @Query("SELECT us FROM UserSession us WHERE us.userId = :userId AND us.revoked = false AND us.expiresAt > :now ORDER BY us.lastActivity DESC")
    List<UserSession> findActiveSessionsByUserId(@Param("userId") Long userId, @Param("now") Instant now);

    @Query("SELECT COUNT(us) FROM UserSession us WHERE us.userId = :userId AND us.revoked = false AND us.expiresAt > :now")
    long countActiveSessionsByUserId(@Param("userId") Long userId, @Param("now") Instant now);

    @Modifying
    @Query("UPDATE UserSession us SET us.revoked = true, us.revokedAt = :now, us.revokeReason = :reason WHERE us.userId = :userId AND us.revoked = false")
    int revokeAllSessionsForUser(@Param("userId") Long userId, @Param("now") Instant now, @Param("reason") String reason);

    @Modifying
    @Query("DELETE FROM UserSession us WHERE us.expiresAt < :cutoffDate OR (us.revoked = true AND us.revokedAt < :cutoffDate)")
    int deleteExpiredSessions(@Param("cutoffDate") Instant cutoffDate);
}

