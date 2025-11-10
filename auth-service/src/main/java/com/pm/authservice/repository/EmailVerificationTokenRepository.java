package com.pm.authservice.repository;

import com.pm.authservice.model.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    Optional<EmailVerificationToken> findByToken(String token);
    long deleteByExpiresAtBefore(Instant time);
    void deleteByAuthUserId(Long authUserId);
}
