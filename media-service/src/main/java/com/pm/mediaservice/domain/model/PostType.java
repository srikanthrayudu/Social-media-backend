package com.pm.mediaservice.domain.model;

/**
 * Enumeration of post types
 */
public enum PostType {
    TEXT_ONLY,      // Only text content, no images
    IMAGE,          // Single image with optional text
    IMAGES,         // Multiple images with optional text
    MIXED           // Text and images combined
}

