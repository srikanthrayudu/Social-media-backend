package com.pm.mediaservice.infrastructure.external;

import com.pm.mediaservice.infrastructure.webhook.UserSyncReceiverController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

/**
 * Client for communicating with the User Service
 * Uses local cache (from webhooks) with HTTP fallback
 */
@Component
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);

    private final RestTemplate restTemplate;
    private final String userServiceUrl;
    private final UserSyncReceiverController userSyncCache;

    public UserServiceClient(
            RestTemplate restTemplate,
            @Value("${services.user-service.url:http://user-service:8081}") String userServiceUrl,
            @Autowired(required = false) UserSyncReceiverController userSyncCache) {
        this.restTemplate = restTemplate;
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
            UserProfileDTO user = restTemplate.getForObject(url, UserProfileDTO.class);
            log.debug("✅ Fetched user via HTTP (internal endpoint): {}", userId);
            return Optional.ofNullable(user);
        } catch (RestClientException e) {
            log.warn("❌ User not found: {} - {}", userId, e.getMessage());
            return Optional.empty();
        }
    }

    private UserProfileDTO mapToUserProfile(String userId, Map<String, Object> data) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(userId);
        dto.setUsername((String) data.get("username"));
        dto.setName((String) data.get("name"));
        dto.setProfilePictureUrl((String) data.get("avatarUrl"));
        dto.setBio((String) data.get("bio"));
        dto.setActive((Boolean) data.getOrDefault("active", true));
        return dto;
    }

    /**
     * Check if user exists (lightweight validation)
     * Strategy: Cache first, then HTTP /exists endpoint, fallback to full user fetch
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

        // 2. Try lightweight /internal/users/{id}/exists endpoint (FAST - minimal data transfer, no auth required)
        try {
            String url = userServiceUrl + "/internal/users/" + userId + "/exists";
            Boolean exists = restTemplate.getForObject(url, Boolean.class);
            if (exists != null) {
                log.debug("✅ User existence checked via /internal/users/exists endpoint: {}", exists);
                return exists;
            }
        } catch (RestClientException e) {
            log.debug("⚠️ /internal/users/exists endpoint not available or user-service down, trying fallback");
        }

        // 3. Fallback to full user fetch (SLOWER - transfers full user object)
        try {
            Optional<UserProfileDTO> user = getUser(userId);
            boolean exists = user.isPresent();
            log.debug("✅ User existence checked via full fetch: {}", exists);
            return exists;
        } catch (RestClientException e) {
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
     * Get user's upload quota information from user-service
     * Falls back to default quota if user-service unavailable
     *
     * User-service now returns: maxPosts=2000, maxReels=2000 by default
     * We map maxReels -> maxVideos for media uploads
     */
    public UserQuotaDTO getUserQuota(String userId) {
        try {
            String url = userServiceUrl + "/internal/users/" + userId + "/quota";

            // Fetch quota from user-service (returns UserQuotaResponse with posts/reels)
            UserServiceQuotaResponse userServiceQuota = restTemplate.getForObject(url, UserServiceQuotaResponse.class);

            // Validate quota has sensible values
            if (userServiceQuota != null && userServiceQuota.getMaxReels() != null && userServiceQuota.getMaxReels() > 0) {
                log.debug("✅ Fetched quota for user: {} (maxPosts={}, maxReels={}) via internal endpoint",
                         userId, userServiceQuota.getMaxPosts(), userServiceQuota.getMaxReels());

                // Convert to media-service quota format
                UserQuotaDTO mediaQuota = userServiceQuota.toMediaQuota();
                log.debug("📊 Mapped to media quota: maxVideos={}", mediaQuota.getMaxVideos());
                return mediaQuota;
            } else {
                log.warn("⚠️ Quota endpoint returned invalid data for user {}, using defaults", userId);
            }
        } catch (RestClientException e) {
            log.warn("⚠️ Failed to fetch quota for user {} via internal endpoint, using defaults: {}", userId, e.getMessage());
        } catch (Exception e) {
            log.warn("⚠️ Unexpected error fetching quota for user {}, using defaults: {}", userId, e.getMessage());
        }

        // Return default quota if service unavailable or returns invalid data
        UserQuotaDTO defaultQuota = UserQuotaDTO.defaultQuota();
        log.info("📊 Using default quota for user {}: {}", userId, defaultQuota.getRemainingQuotaInfo());
        return defaultQuota;
    }

    /**
     * Increment user's reel count after successful upload
     * Called by media-service when a reel is successfully created
     */
    public void incrementReelCount(String userId) {
        try {
            String url = userServiceUrl + "/internal/users/" + userId + "/increment/reels";
            restTemplate.postForObject(url, null, Void.class);
            log.debug("✅ Incremented reel count for user {}", userId);
        } catch (RestClientException e) {
            log.warn("⚠️ Failed to increment reel count for user {}: {}", userId, e.getMessage());
            // Don't throw - this is a non-critical operation
        }
    }

    /**
     * Increment user's post count after successful upload
     * Called by media-service when a post is successfully created
     */
    public void incrementPostCount(String userId) {
        try {
            String url = userServiceUrl + "/internal/users/" + userId + "/increment/posts";
            restTemplate.postForObject(url, null, Void.class);
            log.debug("✅ Incremented post count for user {}", userId);
        } catch (RestClientException e) {
            log.warn("⚠️ Failed to increment post count for user {}: {}", userId, e.getMessage());
            // Don't throw - this is a non-critical operation
        }
    }

    /**
     * Decrement user's reel count (e.g., when reel is deleted)
     */
    public void decrementReelCount(String userId) {
        try {
            String url = userServiceUrl + "/internal/users/" + userId + "/decrement/reels";
            restTemplate.postForObject(url, null, Void.class);
            log.debug("✅ Decremented reel count for user {}", userId);
        } catch (RestClientException e) {
            log.warn("⚠️ Failed to decrement reel count for user {}: {}", userId, e.getMessage());
        }
    }

    /**
     * Decrement user's post count (e.g., when post is deleted)
     */
    public void decrementPostCount(String userId) {
        try {
            String url = userServiceUrl + "/internal/users/" + userId + "/decrement/posts";
            restTemplate.postForObject(url, null, Void.class);
            log.debug("✅ Decremented post count for user {}", userId);
        } catch (RestClientException e) {
            log.warn("⚠️ Failed to decrement post count for user {}: {}", userId, e.getMessage());
        }
    }
}
