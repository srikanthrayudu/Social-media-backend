package com.pm.mediaservice.application.mapper;

import com.pm.mediaservice.application.dto.ReelResponse;
import com.pm.mediaservice.domain.model.ReelAggregate;
import com.pm.mediaservice.infrastructure.storage.IStorageService;

import java.util.ArrayList;

/**
 * Application mapper - converts domain models to DTOs
 */
public final class ReelApplicationMapper {

    private ReelApplicationMapper() {}

    /**
     * Convert aggregate to response without signed URLs
     */
    public static ReelResponse toResponse(ReelAggregate aggregate) {
        if (aggregate == null) return null;

        return new ReelResponse(
                aggregate.getId(),
                aggregate.getCreatorId(),
                aggregate.getTitle(),
                aggregate.getDescription(),
                aggregate.getType(),
                aggregate.getMediaUrl(),
                aggregate.getThumbnailUrl(),
                new ArrayList<>(aggregate.getHashtags()),
                new ArrayList<>(aggregate.getTags()),
                new ArrayList<>(aggregate.getCategoryBoxes()),
                aggregate.getUploadTimestamp(),
                aggregate.getDuration(),
                aggregate.getDurationUnit(),
                aggregate.getLanguage(),
                aggregate.getVisibility(),
                aggregate.getLocation(),
                aggregate.getViews(),
                aggregate.getLikes(),
                aggregate.getShares(),
                aggregate.getScore(),
                aggregate.getStatus() == null ? null : aggregate.getStatus().name()
        );
    }

    /**
     * Convert aggregate to response WITH signed URLs for secure access
     * @param aggregate The reel aggregate
     * @param storageService Storage service to generate signed URLs
     * @param expirationMinutes How long the signed URLs should be valid
     * @return ReelResponse with signed URLs
     */
    public static ReelResponse toResponseWithSignedUrls(ReelAggregate aggregate,
                                                         IStorageService storageService,
                                                         int expirationMinutes) {
        if (aggregate == null) return null;

        // Generate signed URLs for media and thumbnail
        String signedMediaUrl = aggregate.getMediaUrl() != null ?
                storageService.generatePresignedUrl(aggregate.getMediaUrl(), expirationMinutes) :
                null;

        String signedThumbnailUrl = aggregate.getThumbnailUrl() != null ?
                storageService.generatePresignedUrl(aggregate.getThumbnailUrl(), expirationMinutes) :
                null;

        return new ReelResponse(
                aggregate.getId(),
                aggregate.getCreatorId(),
                aggregate.getTitle(),
                aggregate.getDescription(),
                aggregate.getType(),
                signedMediaUrl,
                signedThumbnailUrl,
                new ArrayList<>(aggregate.getHashtags()),
                new ArrayList<>(aggregate.getTags()),
                new ArrayList<>(aggregate.getCategoryBoxes()),
                aggregate.getUploadTimestamp(),
                aggregate.getDuration(),
                aggregate.getDurationUnit(),
                aggregate.getLanguage(),
                aggregate.getVisibility(),
                aggregate.getLocation(),
                aggregate.getViews(),
                aggregate.getLikes(),
                aggregate.getShares(),
                aggregate.getScore(),
                aggregate.getStatus() == null ? null : aggregate.getStatus().name()
        );
    }
}

