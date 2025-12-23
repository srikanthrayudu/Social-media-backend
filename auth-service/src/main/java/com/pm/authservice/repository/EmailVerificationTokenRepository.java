package com.pm.authservice.repository;

import com.pm.authservice.model.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    Optional<EmailVerificationToken> findByToken(String token);

    @Transactional
    @Modifying
    Long deleteByExpiresAtBefore(Instant time);

    @Transactional
    @Modifying
    void deleteByAuthUserId(Long authUserId);
}
