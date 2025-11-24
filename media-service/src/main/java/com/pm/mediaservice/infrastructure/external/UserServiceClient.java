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

        // Fallback to HTTP call
        log.debug("⚠️ User {} not in cache, fetching via HTTP", userId);
        try {
            String url = userServiceUrl + "/users/" + userId;
            UserProfileDTO user = restTemplate.getForObject(url, UserProfileDTO.class);
            log.debug("✅ Fetched user via HTTP: {}", userId);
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
     */
    public boolean userExists(String userId) {
        try {
            String url = userServiceUrl + "/users/" + userId + "/exists";
            Boolean exists = restTemplate.getForObject(url, Boolean.class);
            if (exists != null) {
                return exists;
            }
        } catch (RestClientException e) {
            log.debug("Exists endpoint not available, falling back to full fetch");
        }

        // Fallback to full user fetch
        return getUser(userId).isPresent();
    }

    /**
     * Get user's upload quota information
     * Falls back to default quota if user-service unavailable
     */
    public UserQuotaDTO getUserQuota(String userId) {
        try {
            String url = userServiceUrl + "/users/" + userId + "/quota";
            UserQuotaDTO quota = restTemplate.getForObject(url, UserQuotaDTO.class);
            if (quota != null) {
                log.debug("✅ Fetched quota for user: {}", userId);
                return quota;
            }
        } catch (RestClientException e) {
            log.warn("Failed to fetch quota for user {}, using defaults: {}", userId, e.getMessage());
        }

        // Return default quota if service unavailable
        return UserQuotaDTO.defaultQuota();
    }
}

