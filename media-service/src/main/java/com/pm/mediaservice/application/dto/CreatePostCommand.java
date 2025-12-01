package com.pm.mediaservice.application.dto;

import java.util.List;

public record CreatePostCommand(
    String creatorId,
    String title,
    String content,
    List<String> hashtags,
    List<String> tags,
    List<String> categories,
    String language,
    String visibility,
    String location
) {}

