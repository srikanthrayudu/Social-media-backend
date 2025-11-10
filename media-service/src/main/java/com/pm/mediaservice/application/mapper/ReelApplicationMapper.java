package com.pm.mediaservice.application.mapper;

import com.pm.mediaservice.application.dto.ReelResponse;
import com.pm.mediaservice.domain.model.ReelAggregate;

import java.util.ArrayList;

/**
 * Application mapper - converts domain models to DTOs
 */
public final class ReelApplicationMapper {

    private ReelApplicationMapper() {}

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
}

