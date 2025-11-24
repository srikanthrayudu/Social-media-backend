package com.pm.authservice.repository;

import com.pm.authservice.model.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    @Query("SELECT la FROM LoginAttempt la WHERE la.username = :username AND la.createdAt > :since ORDER BY la.createdAt DESC")
    List<LoginAttempt> findRecentAttemptsByUsername(@Param("username") String username, @Param("since") Instant since);

    @Query("SELECT la FROM LoginAttempt la WHERE la.ipAddress = :ipAddress AND la.createdAt > :since ORDER BY la.createdAt DESC")
    List<LoginAttempt> findRecentAttemptsByIp(@Param("ipAddress") String ipAddress, @Param("since") Instant since);

    @Query("SELECT COUNT(la) FROM LoginAttempt la WHERE la.username = :username AND la.successful = false AND la.createdAt > :since")
    long countFailedAttemptsSince(@Param("username") String username, @Param("since") Instant since);

    void deleteByCreatedAtBefore(Instant cutoffDate);
}

