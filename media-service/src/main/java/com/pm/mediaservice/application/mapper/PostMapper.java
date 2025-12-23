package com.pm.mediaservice.application.mapper;

import com.pm.mediaservice.application.dto.PostResponse;
import com.pm.mediaservice.domain.model.PostAggregate;
import com.pm.mediaservice.infrastructure.storage.IStorageService;

import java.util.List;
import java.util.stream.Collectors;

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

    /**
     * Convert post to response WITH signed URLs for secure access to images
     * @param post The post aggregate
     * @param storageService Storage service to generate signed URLs
     * @param expirationMinutes How long the signed URLs should be valid
     * @return PostResponse with signed URLs for images
     */
    public static PostResponse toResponseWithSignedUrls(PostAggregate post,
                                                         IStorageService storageService,
                                                         int expirationMinutes) {
        if (post == null) {
            return null;
        }

        // Generate signed URLs for all image URLs
        List<String> signedImageUrls = null;
        if (post.getImageUrls() != null && !post.getImageUrls().isEmpty()) {
            signedImageUrls = post.getImageUrls().stream()
                .map(url -> storageService.generatePresignedUrl(url, expirationMinutes))
                .collect(Collectors.toList());
        }

        return new PostResponse(
            post.getId(),
            post.getCreatorId(),
            post.getTitle(),
            post.getContent(),
            post.getPostType(),
            signedImageUrls != null ? signedImageUrls : post.getImageUrls(),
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

