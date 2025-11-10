package com.pm.authservice.repository;

import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    List<PasswordResetToken> findByUserOrderByCreatedAtDesc(AppUser user);
    long deleteByUserAndExpiresAtBefore(AppUser user, Instant cutoff);
}

