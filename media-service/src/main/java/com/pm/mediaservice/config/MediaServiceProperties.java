package com.pm.mediaservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuration properties for media service.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 * Uses Duration for all time-based settings to support scaling.
 */
@ConfigurationProperties(prefix = "media")
public record MediaServiceProperties(
        S3Config s3,
        FfmpegConfig ffmpeg,
        UserSyncConfig userSync,
        ServicesConfig services,
        CacheConfig cache,
        SchedulingConfig scheduling
) {
    /**
     * S3/MinIO storage configuration.
     */
    public record S3Config(
            String endpoint,
            String accessKey,
            String secretKey,
            String bucketName,
            String postsBucketName,
            String region,
            boolean simulate
    ) {
        public S3Config {
            if (postsBucketName == null || postsBucketName.isBlank()) {
                postsBucketName = "post-files";
            }
            if (region == null || region.isBlank()) {
                region = "us-east-1";
            }
        }
    }

    /**
     * FFmpeg configuration for video processing.
     */
    public record FfmpegConfig(
            String ffmpegPath,
            String ffprobePath
    ) {
        public FfmpegConfig {
            if (ffmpegPath == null || ffmpegPath.isBlank()) {
                ffmpegPath = "ffmpeg";
            }
            if (ffprobePath == null || ffprobePath.isBlank()) {
                ffprobePath = "ffprobe";
            }
        }
    }

    /**
     * User sync webhook configuration.
     */
    public record UserSyncConfig(
            String webhookSecret
    ) {
        public UserSyncConfig {
            if (webhookSecret == null || webhookSecret.isBlank()) {
                webhookSecret = "default-webhook-secret-change-me";
            }
        }
    }

    /**
     * External services configuration.
     */
    public record ServicesConfig(
            UserServiceConfig userService
    ) {
        public record UserServiceConfig(
                String url
        ) {
            public UserServiceConfig {
                if (url == null || url.isBlank()) {
                    url = "http://user-service:8081";
                }
            }
        }
    }

    /**
     * Cache configuration with Duration-based TTL for scaling.
     */
    public record CacheConfig(
            Duration userCacheTtl,
            Duration cleanupInterval,
            int maxUserCacheSize
    ) {
        public CacheConfig {
            if (userCacheTtl == null) {
                userCacheTtl = Duration.ofMinutes(30);
            }
            if (cleanupInterval == null) {
                cleanupInterval = Duration.ofMinutes(5);
            }
            if (maxUserCacheSize <= 0) {
                maxUserCacheSize = 10000;
            }
        }
    }

    /**
     * Scheduling configuration with Duration-based intervals for scaling.
     */
    public record SchedulingConfig(
            Duration initialDelay,
            Duration fixedRate
    ) {
        public SchedulingConfig {
            if (initialDelay == null) {
                initialDelay = Duration.ofSeconds(30);
            }
            if (fixedRate == null) {
                fixedRate = Duration.ofMinutes(5);
            }
        }
    }

    // Provide defaults for null nested records
    public MediaServiceProperties {
        if (s3 == null) {
            s3 = new S3Config(null, null, null, null, null, null, true);
        }
        if (ffmpeg == null) {
            ffmpeg = new FfmpegConfig(null, null);
        }
        if (userSync == null) {
            userSync = new UserSyncConfig(null);
        }
        if (services == null) {
            services = new ServicesConfig(new ServicesConfig.UserServiceConfig(null));
        }
        if (cache == null) {
            cache = new CacheConfig(null, null, 0);
        }
        if (scheduling == null) {
            scheduling = new SchedulingConfig(null, null);
        }
    }
}

