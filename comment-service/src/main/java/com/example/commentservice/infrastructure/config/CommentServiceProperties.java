package com.example.commentservice.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configuration properties for comment service.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "comment")
public record CommentServiceProperties(
        ModerationConfig moderation,
        ThreadConfig thread
) {
    /**
     * Content moderation configuration.
     */
    public record ModerationConfig(
            boolean enabled,
            List<String> prohibitedKeywords,
            int maxContentLength
    ) {
        public ModerationConfig {
            if (prohibitedKeywords == null) {
                prohibitedKeywords = List.of();
            }
            if (maxContentLength <= 0) {
                maxContentLength = 10000;
            }
        }
    }

    /**
     * Comment thread configuration.
     */
    public record ThreadConfig(
            int maxDepth,
            int maxRepliesPerComment
    ) {
        public ThreadConfig {
            if (maxDepth <= 0) {
                maxDepth = 10;
            }
            if (maxRepliesPerComment <= 0) {
                maxRepliesPerComment = 100;
            }
        }
    }
}

