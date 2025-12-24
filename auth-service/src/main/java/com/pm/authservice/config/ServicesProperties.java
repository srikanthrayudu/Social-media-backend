package com.pm.authservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for external service integrations.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "services")
public record ServicesProperties(
        UserServiceConfig userService) {
    /**
     * User service integration configuration.
     */
    public record UserServiceConfig(
            String url,
            boolean syncEnabled) {
        public UserServiceConfig {
            if (url == null || url.isBlank()) {
                throw new IllegalArgumentException("User service URL cannot be blank");
            }
        }
    }
}
