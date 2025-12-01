package com.pm.mediaservice.application.mapper;

import com.pm.mediaservice.application.dto.PostResponse;
import com.pm.mediaservice.domain.model.PostAggregate;

public class PostMapper {

    public static PostResponse toResponse(PostAggregate post) {
        if (post == null) {
            return null;
        }

        return new PostResponse(
            post.getId(),
            post.getCreatorId(),
            post.getTitle(),
            post.getContent(),
            post.getPostType(),
            post.getImageUrls(),
            post.getHashtags(),
            post.getTags(),
            post.getCategories(),
            post.getViews(),
            post.getLikes(),
            post.getShares(),
            post.getScore(),
            post.getVisibility(),
            post.getLanguage(),
            post.getLocation(),
            post.getStatus(),
            post.getCreatedAt(),
            post.getUpdatedAt()
        );
    }

    private PostMapper() {
        // Utility class
    }
}

