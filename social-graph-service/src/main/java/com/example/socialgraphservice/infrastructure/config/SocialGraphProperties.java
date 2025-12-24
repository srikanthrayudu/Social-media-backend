package com.example.socialgraphservice.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for social graph service.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "social-graph")
public record SocialGraphProperties(
        FeedServiceConfig feedService,
        GraphConfig graph
) {
    /**
     * Feed service integration configuration.
     */
    public record FeedServiceConfig(
            String url,
            int timeoutSeconds
    ) {
        public FeedServiceConfig {
            if (url == null || url.isBlank()) {
                url = "http://feed-service:8083";
            }
            if (timeoutSeconds <= 0) {
                timeoutSeconds = 5;
            }
        }
    }

    /**
     * Graph algorithm configuration.
     */
    public record GraphConfig(
            int maxConnectionsPerUser,
            int maxFollowersReturned
    ) {
        public GraphConfig {
            if (maxConnectionsPerUser <= 0) {
                maxConnectionsPerUser = 5000;
            }
            if (maxFollowersReturned <= 0) {
                maxFollowersReturned = 100;
            }
        }
    }
}

