package com.example.commentservice.infrastructure.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Client for communicating with the Media Service
 * Validates media (posts/reels) and manages comment counts
 *
 * Note: Posts and Reels have SEPARATE ID sequences, so we use specific methods
 */
@Component
public class MediaServiceClient {

    private static final Logger log = LoggerFactory.getLogger(MediaServiceClient.class);

    private final RestTemplate restTemplate;
    private final String mediaServiceUrl;

    public MediaServiceClient(
            RestTemplate restTemplate,
            @Value("${services.media-service.url:http://media-service:8082}") String mediaServiceUrl) {
        this.restTemplate = restTemplate;
        this.mediaServiceUrl = mediaServiceUrl;
    }

    /**
     * Check if a post exists
     * @param postId The post ID to check
     * @return true if post exists, false otherwise
     */
    public boolean postExists(Long postId) {
        try {
            String url = mediaServiceUrl + "/internal/posts/" + postId + "/exists";
            Boolean exists = restTemplate.getForObject(url, Boolean.class);
            log.debug("✅ Post {} exists: {}", postId, exists);
            return Boolean.TRUE.equals(exists);
        } catch (RestClientException e) {
            log.warn("⚠️ Failed to check if post {} exists: {}", postId, e.getMessage());
            return false;
        }
    }

    /**
     * Check if a reel exists
     * @param reelId The reel ID to check
     * @return true if reel exists, false otherwise
     */
    public boolean reelExists(Long reelId) {
        try {
            String url = mediaServiceUrl + "/internal/reels/" + reelId + "/exists";
            Boolean exists = restTemplate.getForObject(url, Boolean.class);
            log.debug("✅ Reel {} exists: {}", reelId, exists);
            return Boolean.TRUE.equals(exists);
        } catch (RestClientException e) {
            log.warn("⚠️ Failed to check if reel {} exists: {}", reelId, e.getMessage());
            return false;
        }
    }

    /**
     * Increment comment count on a post
     * @param postId The post ID
     */
    public void incrementPostCommentCount(Long postId) {
        try {
            String url = mediaServiceUrl + "/internal/posts/" + postId + "/increment/comments";
            restTemplate.postForObject(url, null, Void.class);
            log.debug("✅ Incremented comment count for post {}", postId);
        } catch (RestClientException e) {
            log.error("❌ Failed to increment comment count for post {}: {}", postId, e.getMessage());
        }
    }

    /**
     * Increment comment count on a reel
     * @param reelId The reel ID
     */
    public void incrementReelCommentCount(Long reelId) {
        try {
            String url = mediaServiceUrl + "/internal/reels/" + reelId + "/increment/comments";
            restTemplate.postForObject(url, null, Void.class);
            log.debug("✅ Incremented comment count for reel {}", reelId);
        } catch (RestClientException e) {
            log.error("❌ Failed to increment comment count for reel {}: {}", reelId, e.getMessage());
        }
    }

    /**
     * Decrement comment count on a post
     * @param postId The post ID
     */
    public void decrementPostCommentCount(Long postId) {
        try {
            String url = mediaServiceUrl + "/internal/posts/" + postId + "/decrement/comments";
            restTemplate.postForObject(url, null, Void.class);
            log.debug("✅ Decremented comment count for post {}", postId);
        } catch (RestClientException e) {
            log.error("❌ Failed to decrement comment count for post {}: {}", postId, e.getMessage());
        }
    }

    /**
     * Decrement comment count on a reel
     * @param reelId The reel ID
     */
    public void decrementReelCommentCount(Long reelId) {
        try {
            String url = mediaServiceUrl + "/internal/reels/" + reelId + "/decrement/comments";
            restTemplate.postForObject(url, null, Void.class);
            log.debug("✅ Decremented comment count for reel {}", reelId);
        } catch (RestClientException e) {
            log.error("❌ Failed to decrement comment count for reel {}: {}", reelId, e.getMessage());
        }
    }
}

