package com.pm.authservice.service;

import com.pm.authservice.model.UserSession;
import com.pm.authservice.repository.UserSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.pm.authservice.config.AuthProperties;
import io.micrometer.observation.annotation.Observed;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;

/**
 * Manages user sessions for JWT token tracking and revocation
 */
@Service
@Observed(name = "session.management.service")
public class SessionManagementService {

    private static final Logger log = LoggerFactory.getLogger(SessionManagementService.class);

    private final UserSessionRepository sessionRepository;

    private final AuthProperties authProperties;

    public SessionManagementService(UserSessionRepository sessionRepository, AuthProperties authProperties) {
        this.sessionRepository = sessionRepository;
        this.authProperties = authProperties;
    }

    /**
     * Creates a new session for a user
     */
    @Transactional
    public UserSession createSession(Long userId, String token, String ipAddress, String userAgent) {
        String tokenHash = hashToken(token);

        // Check concurrent session limit
        long activeSessions = sessionRepository.countActiveSessionsByUserId(userId, Instant.now());
        if (activeSessions >= authProperties.session().maxConcurrentSessions()) {
            // Revoke oldest session
            revokeOldestSession(userId);
        }

        UserSession session = new UserSession();
        session.setUserId(userId);
        session.setTokenHash(tokenHash);
        session.setIpAddress(ipAddress);
        session.setUserAgent(userAgent);
        session.setCreatedAt(Instant.now());
        session.setLastActivity(Instant.now());
        session.setExpiresAt(Instant.now().plus(authProperties.jwt().expirationHours(), ChronoUnit.HOURS));
        session.setRevoked(false);

        return sessionRepository.save(session);
    }

    /**
     * Validates if a session is active and updates last activity
     */
    @Transactional
    public boolean validateSession(String token) {
        String tokenHash = hashToken(token);

        return sessionRepository.findByTokenHash(tokenHash)
                .map(session -> {
                    if (session.isRevoked()) {
                        return false;
                    }

                    if (Instant.now().isAfter(session.getExpiresAt())) {
                        session.setRevoked(true);
                        session.setRevokedAt(Instant.now());
                        session.setRevokeReason("EXPIRED");
                        sessionRepository.save(session);
                        return false;
                    }

                    // Update last activity
                    session.setLastActivity(Instant.now());
                    sessionRepository.save(session);

                    return true;
                })
                .orElse(false);
    }

    /**
     * Revokes a specific session
     */
    @Transactional
    public boolean revokeSession(String token, String reason) {
        String tokenHash = hashToken(token);

        return sessionRepository.findByTokenHash(tokenHash)
                .map(session -> {
                    if (!session.isRevoked()) {
                        session.setRevoked(true);
                        session.setRevokedAt(Instant.now());
                        session.setRevokeReason(reason);
                        sessionRepository.save(session);
                        log.info("Session revoked for user {} - Reason: {}", session.getUserId(), reason);
                        return true;
                    }
                    return false;
                })
                .orElse(false);
    }

    /**
     * Revokes all sessions for a user
     */
    @Transactional
    public int revokeAllSessions(Long userId, String reason) {
        int count = sessionRepository.revokeAllSessionsForUser(userId, Instant.now(), reason);
        log.info("Revoked {} sessions for user {} - Reason: {}", count, userId, reason);
        return count;
    }

    /**
     * Gets all active sessions for a user
     */
    public List<UserSession> getActiveSessions(Long userId) {
        return sessionRepository.findActiveSessionsByUserId(userId, Instant.now());
    }

    /**
     * Revokes the oldest session for a user (when max concurrent sessions reached)
     */
    @Transactional
    protected void revokeOldestSession(Long userId) {
        List<UserSession> activeSessions = sessionRepository.findActiveSessionsByUserId(userId, Instant.now());
        if (!activeSessions.isEmpty()) {
            UserSession oldest = activeSessions.get(activeSessions.size() - 1);
            oldest.setRevoked(true);
            oldest.setRevokedAt(Instant.now());
            oldest.setRevokeReason("MAX_CONCURRENT_SESSIONS_EXCEEDED");
            sessionRepository.save(oldest);
            log.info("Revoked oldest session for user {} due to concurrent session limit", userId);
        }
    }

    /**
     * Cleanup expired sessions (should be run periodically)
     */
    @Transactional
    public int cleanupExpiredSessions(int retentionDays) {
        Instant cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS);
        int deleted = sessionRepository.deleteExpiredSessions(cutoff);
        if (deleted > 0) {
            log.info("Cleaned up {} expired sessions", deleted);
        }
        return deleted;
    }

    /**
     * Hashes a JWT token using SHA-256
     */
    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
}
