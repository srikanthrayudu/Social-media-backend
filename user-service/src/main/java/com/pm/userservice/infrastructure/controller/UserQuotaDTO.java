package com.pm.userservice.infrastructure.controller;

/**
 * DTO for user quota information
 * Converted to record for Java 25 migration.
 */
public record UserQuotaDTO(
        Long userId,
        Long totalStorageBytes,
        Long usedStorageBytes,
        Long remainingStorageBytes,
        Integer totalVideos,
        Integer maxVideos,
        boolean canUpload) {
    public UserQuotaDTO() {
        this(null, 5L * 1024 * 1024 * 1024, 0L, 5L * 1024 * 1024 * 1024, 0, 1000, true);
    }

    public boolean canUpload(long fileSizeBytes) {
        return canUpload && (usedStorageBytes + fileSizeBytes <= totalStorageBytes) && (totalVideos < maxVideos);
    }

    public String getRemainingQuotaInfo() {
        return String.format("Used: %d MB / %d MB, Videos: %d / %d",
                usedStorageBytes / (1024 * 1024),
                totalStorageBytes / (1024 * 1024),
                totalVideos,
                maxVideos);
    }
}
