package com.pm.mediaservice.infrastructure.external;

/**
 * DTO to match user-service UserQuotaResponse
 * This is what user-service actually returns from /internal/users/{id}/quota
 */
public class UserServiceQuotaResponse {
    private Long userId;
    private Long currentPosts;
    private Long maxPosts;
    private Long currentReels;
    private Long maxReels;

    public UserServiceQuotaResponse() {}

    /**
     * Convert user-service quota to media-service quota
     * Maps reels quota to videos quota (since media-service handles video uploads)
     */
    public UserQuotaDTO toMediaQuota() {
        UserQuotaDTO quota = new UserQuotaDTO();

        // Map reels to videos (media-service primarily handles video/reel uploads)
        quota.setMaxVideos(maxReels != null ? maxReels : 2000L);
        quota.setCurrentVideos(currentReels != null ? currentReels : 0L);

        // Set reasonable storage limits based on video count
        // Assume average 50MB per video for quota calculation
        long avgVideoSize = 50L * 1024 * 1024; // 50MB
        quota.setMaxStorageBytes(50L * 1024 * 1024 * 1024); // 50GB total storage
        quota.setMaxVideoSizeBytes(500L * 1024 * 1024);     // 500MB max per video
        quota.setCurrentStorageBytes(0L); // Would need separate tracking for actual storage

        return quota;
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getCurrentPosts() {
        return currentPosts;
    }

    public void setCurrentPosts(Long currentPosts) {
        this.currentPosts = currentPosts;
    }

    public Long getMaxPosts() {
        return maxPosts;
    }

    public void setMaxPosts(Long maxPosts) {
        this.maxPosts = maxPosts;
    }

    public Long getCurrentReels() {
        return currentReels;
    }

    public void setCurrentReels(Long currentReels) {
        this.currentReels = currentReels;
    }

    public Long getMaxReels() {
        return maxReels;
    }

    public void setMaxReels(Long maxReels) {
        this.maxReels = maxReels;
    }
}

