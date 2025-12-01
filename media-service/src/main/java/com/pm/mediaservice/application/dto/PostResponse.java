package com.pm.mediaservice.application.dto;

import com.pm.mediaservice.domain.model.PostType;
import com.pm.mediaservice.domain.model.ProcessingStatus;

import java.time.Instant;
import java.util.List;

public record PostResponse(
    Long id,
    String creatorId,
    String title,
    String content,
    PostType postType,
    List<String> imageUrls,
    List<String> hashtags,
    List<String> tags,
    List<String> categories,
    long views,
    long likes,
    long shares,
    double score,
    String visibility,
    String language,
    String location,
    ProcessingStatus status,
    Instant createdAt,
    Instant updatedAt
) {}

