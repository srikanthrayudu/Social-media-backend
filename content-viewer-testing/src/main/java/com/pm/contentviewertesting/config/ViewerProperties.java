package com.pm.contentviewertesting.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuration properties for Content Viewer Testing
 * Converted to immutable record for Spring Boot 4/Spring 7 compliance.
 */
@ConfigurationProperties(prefix = "viewer")
public record ViewerProperties(
        @DefaultValue("http://localhost:8083") String baseUrl,
        @DefaultValue("false") boolean useGateway,
        @DefaultValue("http://localhost:8080") String gatewayBaseUrl,
        @DefaultValue("/feed") String feedPath,
        @DefaultValue("/interaction") String interactionPath,
        String jwtToken,
        @DefaultValue("demo") String authUsername,
        @DefaultValue("demo") String authPassword,
        @DefaultValue("true") boolean authEnabled) {
    public String getEffectiveBaseUrl() {
        return useGateway ? gatewayBaseUrl : baseUrl;
    }
}
