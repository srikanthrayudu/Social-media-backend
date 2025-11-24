package com.pm.mediaservice.infrastructure.external;

/**
 * User Quota DTO
 * Defines upload limits for users
 */
public class UserQuotaDTO {
    private long maxVideos;           // Maximum videos allowed
    private long maxStorageBytes;     // Maximum storage in bytes
    private long maxVideoSizeBytes;   // Maximum single video size
    private long currentVideos;       // Current video count
    private long currentStorageBytes; // Current storage used

    public UserQuotaDTO() {}

    /**
     * Create default quota for users
     */
    public static UserQuotaDTO defaultQuota() {
        UserQuotaDTO quota = new UserQuotaDTO();
        quota.maxVideos = 100;
        quota.maxStorageBytes = 10L * 1024 * 1024 * 1024; // 10GB
        quota.maxVideoSizeBytes = 100L * 1024 * 1024;     // 100MB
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

