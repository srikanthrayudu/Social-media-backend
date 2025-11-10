package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Reel;

/**
 * Mapper for converting internal domain models to API DTOs.
 */
public final class ReelMapper {

    private ReelMapper() {}

    public static ReelDto toDto(Reel r) {
        if (r == null) return null;
        return new ReelDto(
                r.getId(),
                r.getTitle(),
                r.getDescription(),
                r.getCreatorId(),
                r.getViews(),
                r.getLikes(),
                r.getWatchTime(),
                r.getShares(),
                r.getCategory(),
                r.getScore(),
                r.getMediaUrl(),
                r.getThumbnailUrl()
        );
    }
}

