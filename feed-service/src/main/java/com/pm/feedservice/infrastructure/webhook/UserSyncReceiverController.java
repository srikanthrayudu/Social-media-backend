package com.pm.feedservice.infrastructure.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pm.feedservice.infrastructure.config.UserSyncProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Webhook receiver for user sync events from user-service.
 * Uses Duration-based scheduling for cache cleanup and scaling.
 */
@RestController
@RequestMapping("/api/v1/internal/user-sync")
public class UserSyncReceiverController {

    private static final Logger log = LoggerFactory.getLogger(UserSyncReceiverController.class);

    private final Map<String, CachedUser> userCache = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;
    private final String webhookSecret;
    private final Duration cacheTtl;
    private final int maxCacheSize;

    public UserSyncReceiverController(
            ObjectMapper objectMapper,
            UserSyncProperties userSyncProperties) {
        this.objectMapper = objectMapper;
        this.webhookSecret = userSyncProperties.webhook().secret();
        this.cacheTtl = userSyncProperties.cache().ttl();
        this.maxCacheSize = userSyncProperties.cache().maxSize();
    }

    /**
     * Scheduled cache cleanup using Duration-based configuration.
     * The schedule is configured via application properties for scaling flexibility.
     */
    @Scheduled(
            initialDelayString = "${user.sync.scheduling.initial-delay:PT10S}",
            fixedRateString = "${user.sync.scheduling.fixed-rate:PT1M}"
    )
    public void cleanupExpiredCache() {
        Instant cutoff = Instant.now().minus(cacheTtl);
        int before = userCache.size();

        userCache.entrySet().removeIf(entry -> entry.getValue().cachedAt().isBefore(cutoff));

        int removed = before - userCache.size();
        if (removed > 0) {
            log.info("🧹 Cache cleanup: removed {} expired entries, {} remaining", removed, userCache.size());
        }
    }

    @PostMapping
    public ResponseEntity<?> handleUserSyncEvent(
            @RequestHeader("X-Webhook-Signature") String signature,
            @RequestHeader(value = "X-Event-Type", required = false) String eventType,
            @RequestHeader(value = "X-Event-Id", required = false) String eventId,
            @RequestBody UserSyncEventPayload payload) {

        log.info("📨 Received user sync event: {} for user: {}", eventType, payload.userId());

        try {
            if (!verifySignature(payload, signature)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid signature"));
            }

            handleEvent(payload);
            return ResponseEntity.ok(Map.of("status", "success"));

        } catch (Exception e) {
            log.error("❌ Failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    private void handleEvent(UserSyncEventPayload event) {
        String userId = event.userId();

        // Enforce max cache size for scaling
        if (userCache.size() >= maxCacheSize && !userCache.containsKey(userId)) {
            log.warn("⚠️ Cache at max capacity ({}), skipping user {}", maxCacheSize, userId);
            return;
        }

        switch (event.eventType()) {
            case USER_CREATED, USER_UPDATED -> {
                userCache.put(userId, new CachedUser(event.userData(), Instant.now()));
                log.info("✅ User {} cached for feed personalization", userId);
            }
            case USER_PREFERENCES_UPDATED -> {
                CachedUser existing = userCache.get(userId);
                Map<String, Object> userData = existing != null
                        ? new ConcurrentHashMap<>(existing.data())
                        : new ConcurrentHashMap<>();
                userData.putAll(event.userData());
                userCache.put(userId, new CachedUser(userData, Instant.now()));
                log.info("✅ User {} preferences updated", userId);
            }
            default -> log.debug("Event {} not handled in feed service", event.eventType());
        }
    }

    private boolean verifySignature(UserSyncEventPayload payload, String receivedSignature) {
        try {
            String payloadJson = objectMapper.writeValueAsString(payload);
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(payloadJson.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash).equals(receivedSignature);
        } catch (Exception e) {
            return false;
        }
    }

    public Map<String, Object> getCachedUser(String userId) {
        CachedUser cached = userCache.get(userId);
        if (cached == null) {
            return null;
        }
        // Check if expired
        if (cached.cachedAt().plus(cacheTtl).isBefore(Instant.now())) {
            userCache.remove(userId);
            return null;
        }
        return cached.data();
    }

    /**
     * Get current cache statistics for monitoring/scaling.
     */
    public CacheStats getCacheStats() {
        return new CacheStats(userCache.size(), maxCacheSize, cacheTtl);
    }

    /**
     * Cached user data with timestamp for TTL management.
     */
    private record CachedUser(Map<String, Object> data, Instant cachedAt) {}

    /**
     * Cache statistics for monitoring and scaling decisions.
     */
    public record CacheStats(int currentSize, int maxSize, Duration ttl) {
        public double utilizationPercent() {
            return maxSize > 0 ? (currentSize * 100.0) / maxSize : 0;
        }
    }
}
