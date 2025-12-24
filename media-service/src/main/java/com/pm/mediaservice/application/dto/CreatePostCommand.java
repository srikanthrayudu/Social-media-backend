package com.pm.mediaservice.application.dto;

import java.util.List;

/**
 * Command for creating posts
 * Uses userId for consistency across services
 */
public record CreatePostCommand(
    String userId,
    String title,
    String content,
    List<String> hashtags,
    List<String> tags,
    List<String> categories,
    String language,
    String visibility,
    String location
) {}

