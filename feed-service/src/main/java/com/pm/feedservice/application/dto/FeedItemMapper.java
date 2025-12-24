package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.FeedItem;
import com.pm.feedservice.domain.content.MediaType;

/**
 * Mapper between FeedItem domain model and FeedItemDto.
 */
public class FeedItemMapper {

    public static FeedItemDto toDto(FeedItem item) {
        if (item == null) {
            return null;
        }

        FeedItemDto dto = new FeedItemDto();
        dto.setId(item.getId());
        dto.setType(item.getType());
        dto.setTitle(item.getTitle());
        dto.setCreatorId(item.getCreatorId());
        dto.setCategory(item.getCategory());
        dto.setScore(item.getScore());
        dto.setViews(item.getViews());
        dto.setLikes(item.getLikes());
        dto.setShares(item.getShares());

        // Set the appropriate content based on type
        if (item.getType() == MediaType.REEL && item.getReel() != null) {
            dto.setReel(ReelMapper.toDto(item.getReel()));
        } else if (item.getType() == MediaType.POST && item.getPost() != null) {
            dto.setPost(PostMapper.toDto(item.getPost()));
        }

        return dto;
    }
}

