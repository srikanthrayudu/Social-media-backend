package com.example.commentservice.infrastructure.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Client for communicating with User Service.
 * Used to check user relationships (blocked, restricted) for comment moderation.
 */
@Component
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);

    private final RestClient restClient;
    private final String userServiceUrl;

    public UserServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.services.user-service.url:http://user-service:8081}") String userServiceUrl) {
        this.restClient = restClientBuilder.build();
        this.userServiceUrl = userServiceUrl;
    }

    /**
     * Check if a user has blocked another user.
     * Used to prevent blocked users from commenting on each other's content.
     *
     * @param blockerId The user who might have blocked
     * @param blockedId The user who might be blocked
     * @return true if blockedId is blocked by blockerId
     */
    public boolean isUserBlocked(Long blockerId, Long blockedId) {
        try {
            String url = userServiceUrl + "/api/v1/users/" + blockerId + "/relationships/blocks/" + blockedId + "/status";
            BlockStatusResponse response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(BlockStatusResponse.class);

            if (response != null) {
                log.debug("Block status checked: {} blocked {} = {}", blockerId, blockedId, response.isBlocked());
                return response.isBlocked();
            }
        } catch (Exception e) {
            log.warn("Failed to check block status for {} -> {}: {}", blockerId, blockedId, e.getMessage());
        }
        return false; // Default to not blocked if service unavailable
    }

    /**
     * Check if there's a bidirectional block between two users.
     * Used to prevent any interaction between users who have blocked each other.
     *
     * @param userId1 First user
     * @param userId2 Second user
     * @return true if either user has blocked the other
     */
    public boolean isBlockedBidirectional(Long userId1, Long userId2) {
        try {
            String url = userServiceUrl + "/api/v1/users/" + userId1 + "/relationships/blocks/" + userId2 + "/status";
            BlockStatusResponse response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(BlockStatusResponse.class);

            if (response != null) {
                log.debug("Bidirectional block status: {} <-> {} = {}", userId1, userId2, response.isBidirectional());
                return response.isBidirectional();
            }
        } catch (Exception e) {
            log.warn("Failed to check bidirectional block for {} <-> {}: {}", userId1, userId2, e.getMessage());
        }
        return false;
    }

    /**
     * Check if a user has restricted another user.
     * Restricted users can see content but their comments may be hidden or limited.
     *
     * @param restrictorId The user who might have restricted
     * @param restrictedId The user who might be restricted
     * @return true if restrictedId is restricted by restrictorId
     */
    public boolean isUserRestricted(Long restrictorId, Long restrictedId) {
        try {
            String url = userServiceUrl + "/api/v1/users/" + restrictorId + "/relationships/restrictions/" + restrictedId + "/status";
            RestrictionStatusResponse response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(RestrictionStatusResponse.class);

            if (response != null) {
                log.debug("Restriction status checked: {} restricted {} = {}", restrictorId, restrictedId, response.isRestricted());
                return response.isRestricted();
            }
        } catch (Exception e) {
            log.warn("Failed to check restriction status for {} -> {}: {}", restrictorId, restrictedId, e.getMessage());
        }
        return false;
    }

    /**
     * Check if user exists and is active.
     *
     * @param userId User ID to check
     * @return true if user exists and is active
     */
    public boolean userExists(Long userId) {
        try {
            String url = userServiceUrl + "/internal/users/" + userId + "/exists";
            Boolean exists = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(Boolean.class);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.warn("Failed to check if user {} exists: {}", userId, e.getMessage());
            return false;
        }
    }

    // DTOs for responses
    public record BlockStatusResponse(boolean isBlocked, boolean isBidirectional) {}
    public record RestrictionStatusResponse(boolean isRestricted) {}
}

