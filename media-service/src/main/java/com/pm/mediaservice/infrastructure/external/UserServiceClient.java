package com.pm.mediaservice.infrastructure.external;

import com.pm.mediaservice.infrastructure.webhook.UserSyncReceiverController;
import io.micrometer.observation.annotation.Observed;
import jakarta.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Optional;

/**
 * Client for communicating with the User Service
 * Uses local cache (from webhooks) with HTTP fallback
 */
@Component
@Observed(name = "media.user.service.client")
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);

    private final RestClient restClient;
    private final String userServiceUrl;
    private final UserSyncReceiverController userSyncCache;

    public UserServiceClient(
            RestClient restClient,
            @Value("${services.user-service.url:http://user-service:8081}") String userServiceUrl,
            @Nullable UserSyncReceiverController userSyncCache) {
        this.restClient = restClient;
        this.userServiceUrl = userServiceUrl;
        this.userSyncCache = userSyncCache;
    }

    /**
     * Get user profile for creator enrichment
     * Checks cache first, falls back to HTTP
     */
    public Optional<UserProfileDTO> getUser(String userId) {
        // Try cache first (fast!)
        if (userSyncCache != null && userSyncCache.isUserCached(userId)) {
            Map<String, Object> cachedData = userSyncCache.getCachedUser(userId);
            if (cachedData != null) {
                log.debug("✅ User {} found in cache", userId);
                return Optional.of(mapToUserProfile(userId, cachedData));
            }
        }

        // Fallback to HTTP call using internal endpoint (no auth required)
        log.debug("⚠️ User {} not in cache, fetching via HTTP", userId);
        try {
            String url = userServiceUrl + "/internal/users/" + userId;
            UserProfileDTO user = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(UserProfileDTO.class);
            log.debug("✅ Fetched user via HTTP (internal endpoint): {}", userId);
            return Optional.ofNullable(user);
        } catch (Exception e) {
            log.warn("❌ User not found: {} - {}", userId, e.getMessage());
            return Optional.empty();
        }
    }

    private UserProfileDTO mapToUserProfile(String userId, Map<String, Object> data) {
        return new UserProfileDTO(
                userId,
                (String) data.get("username"),
                (String) data.get("name"),
                (String) data.get("avatarUrl"),
                (String) data.get("bio"),
                (Boolean) data.getOrDefault("verified", false),
                (Boolean) data.getOrDefault("active", true));
    }

    /**
     * Check if user exists (lightweight validation)
     * Strategy: Cache first, then HTTP /exists endpoint, fallback to full user
     * fetch
     */
    public boolean userExists(String userId) {
        // 1. Check local cache first (FASTEST - no network call!)
        if (userSyncCache != null && userSyncCache.isUserCached(userId)) {
            Map<String, Object> cachedData = userSyncCache.getCachedUser(userId);
            if (cachedData != null) {
                Boolean isActive = (Boolean) cachedData.getOrDefault("active", true);
                if (Boolean.TRUE.equals(isActive)) {
                    log.debug("✅ User {} found in cache and active", userId);
                    return true;
                } else {
                    log.debug("⚠️ User {} found in cache but inactive", userId);
                    return false;
                }
            }
        }

        // 2. Try lightweight /internal/users/{id}/exists endpoint (FAST - minimal data
        // transfer, no auth required)
        try {
            String url = userServiceUrl + "/internal/users/" + userId + "/exists";
            Boolean exists = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(Boolean.class);
            if (exists != null) {
                log.debug("✅ User existence checked via /internal/users/exists endpoint: {}", exists);
                return exists;
            }
        } catch (Exception e) {
            log.debug("⚠️ /internal/users/exists endpoint not available or user-service down, trying fallback");
        }

        // 3. Fallback to full user fetch (SLOWER - transfers full user object)
        try {
            Optional<UserProfileDTO> user = getUser(userId);
            boolean exists = user.isPresent();
            log.debug("✅ User existence checked via full fetch: {}", exists);
            return exists;
        } catch (Exception e) {
            log.warn("❌ User-service unavailable, cannot verify user {}: {}", userId, e.getMessage());

            // 4. Final fallback: if cache has user but service is down, trust cache
            if (userSyncCache != null && userSyncCache.isUserCached(userId)) {
                log.warn("⚠️ User-service unavailable but user {} found in cache, trusting cache", userId);
                return true;
            }

            return false; // User not found anywhere
        }
    }

    /**
     * Get user's upload quota information
     * Falls back to default quota if user-service unavailable
     */
    public UserQuotaDTO getUserQuota(String userId) {
        try {
            String url = userServiceUrl + "/internal/users/" + userId + "/quota";
            UserQuotaDTO quota = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(UserQuotaDTO.class);

            // Validate quota has sensible values
            if (quota != null && quota.maxVideos() > 0 && quota.maxStorageBytes() > 0) {
                log.debug("✅ Fetched quota for user: {} via internal endpoint", userId);
                return quota;
            } else {
                log.warn("⚠️ Quota endpoint returned invalid data for user {}, using defaults", userId);
            }
        } catch (Exception e) {
            log.warn("⚠️ Failed to fetch quota for user {} via internal endpoint, using defaults: {}", userId,
                    e.getMessage());
        }

        // Return default quota if service unavailable or returns invalid data
        UserQuotaDTO defaultQuota = UserQuotaDTO.defaultQuota();
        log.info("📊 Using default quota for user {}: {}", userId, defaultQuota.getRemainingQuotaInfo());
        return defaultQuota;
    }
}
