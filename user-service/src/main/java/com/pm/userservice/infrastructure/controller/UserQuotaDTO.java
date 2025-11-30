package com.pm.userservice.infrastructure.controller;

/**
 * DTO for user quota information
 */
public class UserQuotaDTO {
    private Long userId;
    private Long totalStorageBytes;
    private Long usedStorageBytes;
    private Long remainingStorageBytes;
    private Integer totalVideos;
    private Integer maxVideos;
    private boolean canUpload;

    public UserQuotaDTO() {
        // Default quota for all users
        this.totalStorageBytes = 5L * 1024 * 1024 * 1024; // 5 GB
        this.usedStorageBytes = 0L;
        this.remainingStorageBytes = totalStorageBytes;
        this.totalVideos = 0;
        this.maxVideos = 1000;
        this.canUpload = true;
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

    // Getters and setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getTotalStorageBytes() { return totalStorageBytes; }
    public void setTotalStorageBytes(Long totalStorageBytes) { this.totalStorageBytes = totalStorageBytes; }

    public Long getUsedStorageBytes() { return usedStorageBytes; }
    public void setUsedStorageBytes(Long usedStorageBytes) { this.usedStorageBytes = usedStorageBytes; }

    public Long getRemainingStorageBytes() { return remainingStorageBytes; }
    public void setRemainingStorageBytes(Long remainingStorageBytes) { this.remainingStorageBytes = remainingStorageBytes; }

    public Integer getTotalVideos() { return totalVideos; }
    public void setTotalVideos(Integer totalVideos) { this.totalVideos = totalVideos; }

    public Integer getMaxVideos() { return maxVideos; }
    public void setMaxVideos(Integer maxVideos) { this.maxVideos = maxVideos; }

    public boolean isCanUpload() { return canUpload; }
    public void setCanUpload(boolean canUpload) { this.canUpload = canUpload; }
}

