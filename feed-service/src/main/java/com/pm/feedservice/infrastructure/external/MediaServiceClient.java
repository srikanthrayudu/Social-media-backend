package com.pm.feedservice.infrastructure.external;

import com.pm.feedservice.domain.content.Post;
import com.pm.feedservice.domain.content.PostType;
import com.pm.feedservice.domain.content.Reel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Client for Media Service to fetch reels and posts, optionally filtered by category.
 */
@Component
public class MediaServiceClient {
    private static final Logger log = LoggerFactory.getLogger(MediaServiceClient.class);

    private final WebClient webClient;

    public MediaServiceClient(@Qualifier("mediaWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * Fetch latest reels for a category. Maps to internal Reel model with all interaction stats.
     */
    public List<Reel> fetchByCategory(String category, int page, int size) {
        try {
            MediaReelDto[] resp = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/internal/reels/category/{category}")
                            .queryParam("page", Math.max(0, page))
                            .queryParam("size", Math.max(1, size))
                            .build(category))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(MediaReelDto[].class)
                    .blockOptional().orElse(null);
            if (resp == null || resp.length == 0) return Collections.emptyList();
            List<Reel> out = new ArrayList<>(resp.length);
            for (MediaReelDto r : resp) {
                if (r == null || r.id == null) continue;
                String cat = (category != null && !category.isBlank())
                        ? category
                        : (r.categoryBoxes != null && !r.categoryBoxes.isEmpty() ? r.categoryBoxes.get(0) : "General");
                long duration = r.duration != null ? r.duration : 0L;
                out.add(Reel.builder()
                        .id(String.valueOf(r.id))
                        .title(Objects.requireNonNullElse(r.title, "Untitled"))
                        .description(r.description)
                        .creatorId(r.creatorId)
                        .views(r.views != null ? r.views : 0L)
                        .likes(r.likes != null ? r.likes : 0L)
                        .watchTime(duration)
                        .shares(r.shares != null ? r.shares : 0L)
                        .category(cat)
                        .score(r.score != null ? r.score : 0.0)
                        .mediaUrl(r.mediaUrl)
                        .thumbnailUrl(r.thumbnailUrl)
                        .build());
            }
            log.info("Fetched {} reels for category {} from media-service", out.size(), category);
            return out;
        } catch (Exception e) {
            log.warn("Failed to fetch media for category {}: {}", category, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Fetch a specific reel by ID from media-service.
     */
    public Reel fetchById(String reelId) {
        try {
            MediaReelDto resp = webClient.get()
                    .uri("/internal/reels/{id}", reelId)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(MediaReelDto.class)
                    .blockOptional().orElse(null);
            if (resp == null || resp.id == null) return null;

            String cat = (resp.categoryBoxes != null && !resp.categoryBoxes.isEmpty())
                    ? resp.categoryBoxes.get(0) : "General";
            long duration = resp.duration != null ? resp.duration : 0L;

            return Reel.builder()
                    .id(String.valueOf(resp.id))
                    .title(Objects.requireNonNullElse(resp.title, "Untitled"))
                    .description(resp.description)
                    .creatorId(resp.creatorId)
                    .views(resp.views != null ? resp.views : 0L)
                    .likes(resp.likes != null ? resp.likes : 0L)
                    .watchTime(duration)
                    .shares(resp.shares != null ? resp.shares : 0L)
                    .category(cat)
                    .score(resp.score != null ? resp.score : 0.0)
                    .mediaUrl(resp.mediaUrl)
                    .thumbnailUrl(resp.thumbnailUrl)
                    .build();
        } catch (Exception e) {
            log.warn("Failed to fetch media with id {}: {}", reelId, e.getMessage());
            return null;
        }
    }

    /**
     * Fetch latest reels without category filter. Maps all fields including interaction stats.
     */
    public List<Reel> fetchLatest(int size) {
        try {
            MediaReelDto[] resp = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/internal/reels")
                            .queryParam("size", Math.max(1, size))
                            .build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(MediaReelDto[].class)
                    .blockOptional().orElse(null);
            if (resp == null || resp.length == 0) return Collections.emptyList();
            List<Reel> out = new ArrayList<>(resp.length);
            for (MediaReelDto r : resp) {
                if (r == null || r.id == null) continue;
                String cat = (r.categoryBoxes != null && !r.categoryBoxes.isEmpty()) ? r.categoryBoxes.get(0) : "General";
                long duration = r.duration != null ? r.duration : 0L;
                out.add(Reel.builder()
                        .id(String.valueOf(r.id))
                        .title(Objects.requireNonNullElse(r.title, "Untitled"))
                        .description(r.description)
                        .creatorId(r.creatorId)
                        .views(r.views != null ? r.views : 0L)
                        .likes(r.likes != null ? r.likes : 0L)
                        .watchTime(duration)
                        .shares(r.shares != null ? r.shares : 0L)
                        .category(cat)
                        .score(r.score != null ? r.score : 0.0)
                        .mediaUrl(r.mediaUrl)
                        .thumbnailUrl(r.thumbnailUrl)
                        .build());
            }
            log.info("Fetched {} latest reels from media-service", out.size());
            return out;
        } catch (Exception e) {
            log.warn("Failed to fetch latest media: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Fetch posts by category from media-service.
     * Maps to internal Post model with all interaction stats.
     */
    public List<Post> fetchPostsByCategory(String category, int page, int size) {
        try {
            MediaPostDto[] resp = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/internal/posts/category/{category}")
                            .queryParam("page", Math.max(0, page))
                            .queryParam("size", Math.max(1, size))
                            .build(category))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(MediaPostDto[].class)
                    .blockOptional().orElse(null);

            if (resp == null || resp.length == 0) return Collections.emptyList();

            List<Post> out = new ArrayList<>(resp.length);
            for (MediaPostDto p : resp) {
                if (p == null || p.id == null) continue;

                // Determine primary category from categories list
                String cat = (p.categories != null && !p.categories.isEmpty())
                        ? p.categories.get(0)
                        : (category != null && !category.isBlank() ? category : "General");

                // Map media service PostType to feed service PostType
                PostType postType = mapPostType(p.postType);

                out.add(Post.builder()
                        .id(String.valueOf(p.id))
                        .title(Objects.requireNonNullElse(p.title, "Untitled"))
                        .content(p.content)
                        .creatorId(p.creatorId)
                        .postType(postType)
                        .imageUrls(p.imageUrls != null ? p.imageUrls : Collections.emptyList())
                        .hashtags(p.hashtags != null ? p.hashtags : Collections.emptyList())
                        .categories(p.categories != null ? p.categories : Collections.emptyList())
                        .views(p.views != null ? p.views : 0L)
                        .likes(p.likes != null ? p.likes : 0L)
                        .shares(p.shares != null ? p.shares : 0L)
                        .category(cat)
                        .score(p.score != null ? p.score : 0.0)
                        .visibility(p.visibility)
                        .language(p.language)
                        .location(p.location)
                        .build());
            }

            log.info("Fetched {} posts for category {} from media-service", out.size(), category);
            return out;
        } catch (Exception e) {
            log.warn("Failed to fetch posts for category {}: {}", category, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Fetch latest posts without category filter.
     */
    public List<Post> fetchLatestPosts(int page, int size) {
        try {
            MediaPostDto[] resp = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/internal/posts")
                            .queryParam("page", Math.max(0, page))
                            .queryParam("size", Math.max(1, size))
                            .build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(MediaPostDto[].class)
                    .blockOptional().orElse(null);

            if (resp == null || resp.length == 0) return Collections.emptyList();

            List<Post> out = new ArrayList<>(resp.length);
            for (MediaPostDto p : resp) {
                if (p == null || p.id == null) continue;

                String cat = (p.categories != null && !p.categories.isEmpty())
                        ? p.categories.get(0) : "General";

                PostType postType = mapPostType(p.postType);

                out.add(Post.builder()
                        .id(String.valueOf(p.id))
                        .title(Objects.requireNonNullElse(p.title, "Untitled"))
                        .content(p.content)
                        .creatorId(p.creatorId)
                        .postType(postType)
                        .imageUrls(p.imageUrls != null ? p.imageUrls : Collections.emptyList())
                        .hashtags(p.hashtags != null ? p.hashtags : Collections.emptyList())
                        .categories(p.categories != null ? p.categories : Collections.emptyList())
                        .views(p.views != null ? p.views : 0L)
                        .likes(p.likes != null ? p.likes : 0L)
                        .shares(p.shares != null ? p.shares : 0L)
                        .category(cat)
                        .score(p.score != null ? p.score : 0.0)
                        .visibility(p.visibility)
                        .language(p.language)
                        .location(p.location)
                        .build());
            }

            log.info("Fetched {} latest posts from media-service", out.size());
            return out;
        } catch (Exception e) {
            log.warn("Failed to fetch latest posts: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Map media service PostType enum to feed service PostType enum.
     */
    private PostType mapPostType(String postType) {
        if (postType == null) return PostType.TEXT_ONLY;
        try {
            return PostType.valueOf(postType);
        } catch (IllegalArgumentException e) {
            log.warn("Unknown post type: {}, defaulting to TEXT_ONLY", postType);
            return PostType.TEXT_ONLY;
        }
    }

    /**
     * DTO for posts from media-service.
     */
    private static class MediaPostDto {
        public Long id;
        public String creatorId;
        public String title;
        public String content;
        public String postType;  // TEXT_ONLY, IMAGE, IMAGES, MIXED
        public List<String> imageUrls;
        public List<String> hashtags;
        public List<String> tags;
        public List<String> categories;
        public Long views;
        public Long likes;
        public Long shares;
        public Double score;
        public String visibility;
        public String language;
        public String location;
        public String status;
    }

    /**
     * DTO for reels from media-service.
     */
    private static class MediaReelDto {
        public Long id;
        public String title;
        public String description;
        public String creatorId;
        public Long duration;
        public List<String> categoryBoxes;
        public List<String> hashtags;
        public List<String> tags;
        public String mediaUrl;
        public String thumbnailUrl;
        public Long views;
        public Long likes;
        public Long shares;
        public Double score;
        public String status;
    }
}

