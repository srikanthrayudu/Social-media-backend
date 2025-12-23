package com.example.socialgraphservice.infrastructure.integration.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Client for Feed Service Integration
 *
 * INFRASTRUCTURE LAYER:
 * - Notifies Feed Service when follow relationships change
 * - Enables personalized feed generation based on social graph
 */
public class FeedServiceClient {

    private static final Logger log = LoggerFactory.getLogger(FeedServiceClient.class);

    private final RestClient restClient;

    public FeedServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Notify Feed Service when a user follows someone
     * This triggers feed recalculation
     */
    public void notifyUserFollowed(String followerId, String followeeId) {
        try {
            restClient.post()
                .uri("/internal/graph/follow-event")
                .body(Map.of(
                    "followerId", followerId,
                    "followeeId", followeeId,
                    "action", "FOLLOW"
                ))
                .retrieve()
                .toBodilessEntity();

            log.info("Notified Feed Service: {} followed {}", followerId, followeeId);
        } catch (Exception e) {
            log.error("Failed to notify Feed Service about follow event: {}", e.getMessage());
            // Non-critical - don't fail the operation
        }
    }

    /**
     * Notify Feed Service when a user unfollows someone
     */
    public void notifyUserUnfollowed(String followerId, String followeeId) {
        try {
            restClient.post()
                .uri("/internal/graph/follow-event")
                .body(Map.of(
                    "followerId", followerId,
                    "followeeId", followeeId,
                    "action", "UNFOLLOW"
                ))
                .retrieve()
                .toBodilessEntity();

            log.info("Notified Feed Service: {} unfollowed {}", followerId, followeeId);
        } catch (Exception e) {
            log.error("Failed to notify Feed Service about unfollow event: {}", e.getMessage());
        }
    }

    /**
     * Send full following list to Feed Service for feed initialization
     */
    public void syncFollowingList(String userId, List<String> followingUserIds) {
        try {
            restClient.post()
                .uri("/internal/graph/sync-following")
                .body(Map.of(
                    "userId", userId,
                    "following", followingUserIds
                ))
                .retrieve()
                .toBodilessEntity();

            log.info("Synced following list for user {} to Feed Service", userId);
        } catch (Exception e) {
            log.error("Failed to sync following list to Feed Service: {}", e.getMessage());
        }
    }
}

