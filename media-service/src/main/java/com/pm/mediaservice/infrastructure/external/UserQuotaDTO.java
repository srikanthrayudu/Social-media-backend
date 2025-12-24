package com.pm.mediaservice.infrastructure.external;

/**
 * User Quota DTO
 * Defines upload limits for users
 * Maps from user-service UserQuotaResponse (posts/reels) to media-service quota
 */
public class UserQuotaDTO {
    private long maxVideos;           // Maximum videos allowed (mapped from maxReels)
    private long maxStorageBytes;     // Maximum storage in bytes
    private long maxVideoSizeBytes;   // Maximum single video size
    private long currentVideos;       // Current video count (mapped from currentReels)
    private long currentStorageBytes; // Current storage used

    public UserQuotaDTO() {}

    /**
     * Create default quota for users (if user-service is unavailable)
     * Updated to match new user-service defaults: 2000 posts/reels
     */
    public static UserQuotaDTO defaultQuota() {
        UserQuotaDTO quota = new UserQuotaDTO();
        quota.maxVideos = 2000;                            // Updated from 1000 to 2000 (matches user-service default)
        quota.maxStorageBytes = 50L * 1024 * 1024 * 1024; // 50GB storage
        quota.maxVideoSizeBytes = 500L * 1024 * 1024;     // 500MB per video
        quota.currentVideos = 0;
        quota.currentStorageBytes = 0;
        return quota;
    }

    /**
     * Check if user can upload a video of given size
     */
    public boolean canUpload(long videoSize) {
        return currentVideos < maxVideos
                && (currentStorageBytes + videoSize) <= maxStorageBytes
                && videoSize <= maxVideoSizeBytes;
    }

    /**
     * Get remaining quota information
     */
    public String getRemainingQuotaInfo() {
        long remainingVideos = maxVideos - currentVideos;
        long remainingStorage = maxStorageBytes - currentStorageBytes;
        return String.format("Videos: %d/%d, Storage: %.2fGB/%.2fGB",
                currentVideos, maxVideos,
                currentStorageBytes / (1024.0 * 1024 * 1024),
                maxStorageBytes / (1024.0 * 1024 * 1024));
    }

    // Getters and Setters
    public long getMaxVideos() {
        return maxVideos;
    }

    public void setMaxVideos(long maxVideos) {
        this.maxVideos = maxVideos;
    }

    public long getMaxStorageBytes() {
        return maxStorageBytes;
    }

    public void setMaxStorageBytes(long maxStorageBytes) {
        this.maxStorageBytes = maxStorageBytes;
    }

    public long getMaxVideoSizeBytes() {
        return maxVideoSizeBytes;
    }

    public void setMaxVideoSizeBytes(long maxVideoSizeBytes) {
        this.maxVideoSizeBytes = maxVideoSizeBytes;
    }

    public long getCurrentVideos() {
        return currentVideos;
    }

    public void setCurrentVideos(long currentVideos) {
        this.currentVideos = currentVideos;
    }

    public long getCurrentStorageBytes() {
        return currentStorageBytes;
    }

    public void setCurrentStorageBytes(long currentStorageBytes) {
        this.currentStorageBytes = currentStorageBytes;
    }
}

