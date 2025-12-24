package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Post;

/**
 * Mapper between Post domain model and PostDto.
 */
public class PostMapper {

    public static PostDto toDto(Post post) {
        if (post == null) {
            return null;
        }
        return new PostDto(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCreatorId(),
                post.getPostType(),
                post.getImageUrls(),
                post.getHashtags(),
                post.getCategories(),
                post.getViews(),
                post.getLikes(),
                post.getShares(),
                post.getCategory(),
                post.getScore(),
                post.getVisibility(),
                post.getLanguage(),
                post.getLocation()
        );
    }

    public static Post toDomain(PostDto dto) {
        if (dto == null) {
            return null;
        }
        return Post.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .content(dto.getContent())
                .creatorId(dto.getCreatorId())
                .postType(dto.getPostType())
                .imageUrls(dto.getImageUrls())
                .hashtags(dto.getHashtags())
                .categories(dto.getCategories())
                .views(dto.getViews())
                .likes(dto.getLikes())
                .shares(dto.getShares())
                .category(dto.getCategory())
                .score(dto.getScore())
                .visibility(dto.getVisibility())
                .language(dto.getLanguage())
                .location(dto.getLocation())
                .build();
    }
}

