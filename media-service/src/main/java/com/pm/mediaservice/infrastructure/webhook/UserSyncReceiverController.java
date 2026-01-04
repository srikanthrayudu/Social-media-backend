package com.pm.mediaservice.infrastructure.webhook;

import com.pm.mediaservice.config.MediaServiceProperties;
import tools.jackson.databind.ObjectMapper;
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
 * Maintains local cache of user data with Duration-based TTL for scaling.
 */
@RestController
@RequestMapping("/api/v1/internal/user-sync")
public class UserSyncReceiverController {

    private static final Logger log = LoggerFactory.getLogger(UserSyncReceiverController.class);

    // Local cache of user data with timestamp for TTL management
    private final Map<String, CachedUser> userCache = new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper;
    private final String webhookSecret;
    private final Duration cacheTtl;
    private final int maxCacheSize;

    public UserSyncReceiverController(
            ObjectMapper objectMapper,
            MediaServiceProperties properties) {
        this.objectMapper = objectMapper;
        this.webhookSecret = properties.userSync().webhookSecret();
        this.cacheTtl = properties.cache().userCacheTtl();
        this.maxCacheSize = properties.cache().maxUserCacheSize();
    }

    /**
     * Scheduled cache cleanup using Duration-based configuration.
     * The schedule is configured via application properties for scaling flexibility.
     */
    @Scheduled(
            initialDelayString = "${media.scheduling.initial-delay:PT30S}",
            fixedRateString = "${media.scheduling.fixed-rate:PT5M}"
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

        log.info("📨 Received user sync event: {} for user: {} (ID: {})",
                eventType, payload.userId(), eventId);

        try {
            if (!verifySignature(payload, signature)) {
                log.warn("⚠️ Invalid webhook signature for event: {}", eventId);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid signature"));
            }

            handleEvent(payload);

            log.info("✅ User sync event processed: {}", eventType);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "eventId", eventId,
                    "message", "User data cached"));

        } catch (Exception e) {
            log.error("❌ Failed to process user sync event {}: {}", eventType, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to process event", "message", e.getMessage()));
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
            case USER_CREATED, USER_UPDATED, USER_AVATAR_UPDATED -> {
                userCache.put(userId, new CachedUser(event.userData(), Instant.now()));
                log.info("✅ User {} data cached locally", userId);
            }
            case USER_ACTIVATED -> {
                CachedUser existing = userCache.get(userId);
                if (existing != null) {
                    Map<String, Object> updated = new ConcurrentHashMap<>(existing.data());
                    updated.put("active", true);
                    userCache.put(userId, new CachedUser(updated, Instant.now()));
                }
                log.info("✅ User {} marked as active", userId);
            }
            case USER_DEACTIVATED -> {
                CachedUser existing = userCache.get(userId);
                if (existing != null) {
                    Map<String, Object> updated = new ConcurrentHashMap<>(existing.data());
                    updated.put("active", false);
                    userCache.put(userId, new CachedUser(updated, Instant.now()));
                }
                log.info("✅ User {} marked as inactive", userId);
            }
            default -> log.debug("No specific handler for event type: {}", event.eventType());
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
            String computedSignature = Base64.getEncoder().encodeToString(hash);
            return computedSignature.equals(receivedSignature);
        } catch (Exception e) {
            log.error("Failed to verify webhook signature", e);
            return false;
        }
    }

    /**
     * Check if user exists in local cache (fast operation)
     */
    public boolean isUserCached(String userId) {
        CachedUser cached = userCache.get(userId);
        if (cached == null) {
            return false;
        }
        // Check if expired
        if (cached.cachedAt().plus(cacheTtl).isBefore(Instant.now())) {
            userCache.remove(userId);
            return false;
        }
        return true;
    }

    /**
     * Get cached user data
     */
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
     * Directly handle user sync event (called internally from AuthEventHandler)
     */
    public void handleUserSyncEventDirectly(UserSyncEventPayload event) {
        handleEvent(event);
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
