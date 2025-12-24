package com.pm.mediaservice.infrastructure.external;

/**
 * User Quota DTO
 * Defines upload limits for users
 * Converted to record for Java 25 migration.
 */
public record UserQuotaDTO(
        long maxVideos,
        long maxStorageBytes,
        long maxVideoSizeBytes,
        long currentVideos,
        long currentStorageBytes) {
    /**
     * Create default quota for users
     */
    public static UserQuotaDTO defaultQuota() {
        return new UserQuotaDTO(
                1000, // maxVideos: Increased from 100 to 1000
                50L * 1024 * 1024 * 1024, // maxStorageBytes: Increased from 10GB to 50GB
                500L * 1024 * 1024, // maxVideoSizeBytes: Increased from 100MB to 500MB
                0, // currentVideos
                0 // currentStorageBytes
        );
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
        return String.format("Videos: %d/%d, Storage: %.2fGB/%.2fGB",
                currentVideos, maxVideos,
                currentStorageBytes / (1024.0 * 1024 * 1024),
                maxStorageBytes / (1024.0 * 1024 * 1024));
    }

    // Helper methods for backward compatibility if needed,
    // but records provide accessors like maxVideos()
    // Redundant getters removed
}
