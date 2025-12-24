package com.pm.feedservice.domain.content;

/**
 * Types of posts supported in the feed
 */
public enum PostType {
    TEXT_ONLY,      // Only text content, no images
    IMAGE,          // Single image with optional text
    IMAGES,         // Multiple images with optional text
    MIXED           // Text and images combined
}
