package com.pm.contentgeneratortesting.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "contentgen")
public class ContentGenProperties {
    private String baseUrl;
    private String path;
    private int count = 1;
    private int concurrent = 1;
    private long delayMillis = 0;
    private String sampleFile;
    private boolean enabled = false;
    private int videoDurationSeconds = 60; // Default: 1 minute videos

    // New: route through API Gateway when enabled (typically in dev mode)
    private boolean useGateway = false;
    private String gatewayBaseUrl = "http://localhost:8080";

    // Authentication
    private String apiKey;  // API key for testing mode (bypasses JWT)
    private String jwtToken;  // JWT token for production mode

    // Auth-service configuration
    private String authServiceUrl = "http://localhost:8084";  // Direct auth-service URL
    private boolean authenticateFirst = true;  // Authenticate before uploading
    private String authUsername = "demo";  // Username for authentication
    private String authPassword = "demo";  // Password for authentication

    // Seed-by-category configuration (optional)
    private String seedCategories = ""; // CSV; empty disables
    private int seedCountPerCategory = 0; // 0 disables seed mode

    // Reuse video URL mode - metadata-only uploads
    private boolean reuseVideoUrl = false;  // Enable metadata-only mode
    private String sharedMediaUrl;  // URL of video in MinIO to reuse
    private String sharedThumbnailUrl;  // URL of thumbnail in MinIO to reuse
    private Long sharedDurationSeconds = 60L;  // Duration of shared video

    // Optional placeholders (informational; upload flow will always generate mediaUrl server-side)
    private String placeholderMediaUrl = "/base-reel.mp4";
    private String placeholderThumbnailUrl = "/base-reel.jpg";
    private Long placeholderDurationSeconds = 15L;

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    public int getConcurrent() { return concurrent; }
    public void setConcurrent(int concurrent) { this.concurrent = concurrent; }

    public long getDelayMillis() { return delayMillis; }
    public void setDelayMillis(long delayMillis) { this.delayMillis = delayMillis; }

    public String getSampleFile() { return sampleFile; }
    public void setSampleFile(String sampleFile) { this.sampleFile = sampleFile; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public int getVideoDurationSeconds() { return videoDurationSeconds; }
    public void setVideoDurationSeconds(int videoDurationSeconds) { this.videoDurationSeconds = videoDurationSeconds; }


    public boolean isUseGateway() { return useGateway; }
    public void setUseGateway(boolean useGateway) { this.useGateway = useGateway; }

    public String getGatewayBaseUrl() { return gatewayBaseUrl; }
    public void setGatewayBaseUrl(String gatewayBaseUrl) { this.gatewayBaseUrl = gatewayBaseUrl; }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public String getJwtToken() { return jwtToken; }
    public void setJwtToken(String jwtToken) { this.jwtToken = jwtToken; }

    public String getAuthServiceUrl() { return authServiceUrl; }
    public void setAuthServiceUrl(String authServiceUrl) { this.authServiceUrl = authServiceUrl; }

    public boolean isAuthenticateFirst() { return authenticateFirst; }
    public void setAuthenticateFirst(boolean authenticateFirst) { this.authenticateFirst = authenticateFirst; }

    public String getAuthUsername() { return authUsername; }
    public void setAuthUsername(String authUsername) { this.authUsername = authUsername; }

    public String getAuthPassword() { return authPassword; }
    public void setAuthPassword(String authPassword) { this.authPassword = authPassword; }


    public String fullUploadUrl() {
        String selectedBase = useGateway ? gatewayBaseUrl : baseUrl;
        String base = selectedBase.endsWith("/") ? selectedBase.substring(0, selectedBase.length() - 1) : selectedBase;
        String p = path.startsWith("/") ? path : "/" + path;
        return base + p;
    }

    public String getSeedCategories() { return seedCategories; }
    public void setSeedCategories(String seedCategories) { this.seedCategories = seedCategories; }

    public int getSeedCountPerCategory() { return seedCountPerCategory; }
    public void setSeedCountPerCategory(int seedCountPerCategory) { this.seedCountPerCategory = seedCountPerCategory; }

    public boolean isReuseVideoUrl() { return reuseVideoUrl; }
    public void setReuseVideoUrl(boolean reuseVideoUrl) { this.reuseVideoUrl = reuseVideoUrl; }

    public String getSharedMediaUrl() { return sharedMediaUrl; }
    public void setSharedMediaUrl(String sharedMediaUrl) { this.sharedMediaUrl = sharedMediaUrl; }

    public String getSharedThumbnailUrl() { return sharedThumbnailUrl; }
    public void setSharedThumbnailUrl(String sharedThumbnailUrl) { this.sharedThumbnailUrl = sharedThumbnailUrl; }

    public Long getSharedDurationSeconds() { return sharedDurationSeconds; }
    public void setSharedDurationSeconds(Long sharedDurationSeconds) { this.sharedDurationSeconds = sharedDurationSeconds; }

    public String getPlaceholderMediaUrl() { return placeholderMediaUrl; }
    public void setPlaceholderMediaUrl(String placeholderMediaUrl) { this.placeholderMediaUrl = placeholderMediaUrl; }

    public String getPlaceholderThumbnailUrl() { return placeholderThumbnailUrl; }
    public void setPlaceholderThumbnailUrl(String placeholderThumbnailUrl) { this.placeholderThumbnailUrl = placeholderThumbnailUrl; }

    public Long getPlaceholderDurationSeconds() { return placeholderDurationSeconds; }
    public void setPlaceholderDurationSeconds(Long placeholderDurationSeconds) { this.placeholderDurationSeconds = placeholderDurationSeconds; }
}
