package com.pm.contentgeneratortesting.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuration properties for Content Generator Testing
 * Converted to immutable record for Spring Boot 4/Spring 7 compliance.
 */
@ConfigurationProperties(prefix = "contentgen")
public record ContentGenProperties(
        String baseUrl,
        String path,
        @DefaultValue("1") int count,
        @DefaultValue("1") int concurrent,
        @DefaultValue("0") long delayMillis,
        String sampleFile,
        @DefaultValue("false") boolean enabled,
        @DefaultValue("60") int videoDurationSeconds,
        @DefaultValue("false") boolean useGateway,
        @DefaultValue("http://localhost:8080") String gatewayBaseUrl,
        String apiKey,
        String jwtToken,
        @DefaultValue("http://localhost:8084") String authServiceUrl,
        @DefaultValue("true") boolean authenticateFirst,
        @DefaultValue("testuser") String authUsername,
        @DefaultValue("Test@9Secure!") String authPassword,
        @DefaultValue("") String seedCategories,
        @DefaultValue("0") int seedCountPerCategory,
        @DefaultValue("false") boolean reuseVideoUrl,
        String sharedMediaUrl,
        String sharedThumbnailUrl,
        @DefaultValue("60") Long sharedDurationSeconds,
        @DefaultValue("/base-reel.mp4") String placeholderMediaUrl,
        @DefaultValue("/base-reel.jpg") String placeholderThumbnailUrl,
        @DefaultValue("15") Long placeholderDurationSeconds) {
    public String fullUploadUrl() {
        String selectedBase = useGateway ? gatewayBaseUrl : baseUrl;
        String base = selectedBase.endsWith("/") ? selectedBase.substring(0, selectedBase.length() - 1) : selectedBase;
        String p = path.startsWith("/") ? path : "/" + path;
        return base + p;
    }
}
