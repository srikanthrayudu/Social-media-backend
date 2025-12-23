package com.example.commentservice.infrastructure.config;

import com.example.commentservice.domain.service.KeywordDetectionService;
import com.example.commentservice.domain.service.ContentSimilarityService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Configuration for Domain Services
 *
 * Infrastructure Layer:
 * - Wires up domain services as Spring beans
 * - Configures domain services with appropriate settings
 * - Keeps domain layer free of Spring dependencies
 *
 * Note: The domain service itself has no Spring annotations.
 * This configuration class bridges the gap between Spring and domain.
 */
@Configuration
public class DomainServiceConfiguration {

    /**
     * Configure the KeywordDetectionService with prohibited keywords.
     *
     * In a real application, these keywords could be:
     * - Loaded from a database
     * - Read from configuration files
     * - Managed through an admin interface
     * - Updated dynamically at runtime
     */
    @Bean
    public KeywordDetectionService keywordDetectionService() {
        Set<String> prohibitedKeywords = new HashSet<>(Arrays.asList(
            // Content moderation keywords (examples)
            "spam",
            "scam",
            "phishing",
            "hate",
            "abuse",
            "violence",
            "explicit",
            // Add more as needed
            "badword1",
            "badword2",
            "inappropriate"
        ));

        // Case-insensitive matching
        return new KeywordDetectionService(prohibitedKeywords, false);
    }

    /**
     * Configure the ContentSimilarityService for duplicate detection.
     *
     * Uses Rabin-Karp algorithm to detect similar or duplicate content.
     * This helps prevent spam and bot activity.
     *
     * Configuration:
     * - Minimum match length: 15 characters (substrings shorter than this are ignored)
     * - Similarity threshold: 0.75 (75% similarity required to flag as duplicate)
     *
     * In a real application, these could be:
     * - Configured via application.properties
     * - Adjusted dynamically based on spam patterns
     * - Different thresholds for different content types
     */
    @Bean
    public ContentSimilarityService contentSimilarityService() {
        // Minimum substring length of 15 chars, 75% similarity threshold
        return new ContentSimilarityService(15, 0.75);
    }
}

