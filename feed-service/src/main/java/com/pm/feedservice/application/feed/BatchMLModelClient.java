package com.pm.feedservice.application.feed;

import com.pm.feedservice.application.dto.CategoryBatchRequest;
import com.pm.feedservice.application.dto.CategoryBatchResponse;
import com.pm.feedservice.application.dto.ReelMetadataDto;
import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.domain.feed.BoxParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ML Model client for batch processing of reels by category.
 * Sends category batches to ML model and receives ranked results.
 */
@Component
public class BatchMLModelClient {
    private static final Logger log = LoggerFactory.getLogger(BatchMLModelClient.class);

    private final WebClient webClient;

    public BatchMLModelClient(@Qualifier("mlWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * Send a category batch to ML model for ranking.
     *
     * @param request The batch request containing reels and params
     * @return Response with ranked reels or fallback if ML call fails
     */
    public CategoryBatchResponse rankBatch(CategoryBatchRequest request) {
        if (request == null || request.getReels() == null || request.getReels().isEmpty()) {
            return new CategoryBatchResponse(request != null ? request.getCategory() : "unknown",
                                             List.of(), 0, 0);
        }

        log.debug("Sending batch {}/{} for category {} with {} reels to ML model",
                 request.getBatchNumber(), request.getTotalBatches(),
                 request.getCategory(), request.size());

        try {
            MLBatchRequest mlRequest = createMLRequest(request);

            MLBatchResponse mlResponse = webClient.post()
                .uri("/rank/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(mlRequest))
                .retrieve()
                .bodyToMono(MLBatchResponse.class)
                .blockOptional()
                .orElse(null);

            if (mlResponse != null && mlResponse.rankedReels != null) {
                log.debug("ML model returned {} ranked reels for category {}",
                         mlResponse.rankedReels.size(), request.getCategory());
                return convertToResponse(mlResponse, request);
            } else {
                log.warn("ML model returned null response, using fallback ranking");
                return fallbackRank(request);
            }

        } catch (Exception e) {
            log.warn("ML model call failed for category {}: {}, using fallback",
                    request.getCategory(), e.getMessage());
            return fallbackRank(request);
        }
    }

    /**
     * Create ML-compatible request from batch request.
     */
    private MLBatchRequest createMLRequest(CategoryBatchRequest request) {
        List<MLReelDto> mlReels = request.getReels().stream()
            .map(this::toMLReel)
            .collect(Collectors.toList());

        MLBoxParams mlParams = new MLBoxParams(
            request.getBoxParams().getWViews(),
            request.getBoxParams().getWLikes(),
            request.getBoxParams().getWWatchTime(),
            request.getBoxParams().getWShares()
        );

        return new MLBatchRequest(
            request.getCategory(),
            mlReels,
            mlParams,
            request.getBatchNumber(),
            request.getTotalBatches()
        );
    }

    private MLReelDto toMLReel(ReelMetadataDto dto) {
        MLReelDto reel = new MLReelDto();
        reel.id = dto.getStaticMetadata().getId();
        reel.title = dto.getStaticMetadata().getTitle();
        reel.description = dto.getStaticMetadata().getDescription();
        reel.creatorId = dto.getStaticMetadata().getCreatorId();
        reel.category = dto.getStaticMetadata().getCategory();
        reel.views = dto.getInteractionMetadata().getViews();
        reel.likes = dto.getInteractionMetadata().getLikes();
        reel.watchTime = dto.getInteractionMetadata().getWatchTime();
        reel.shares = dto.getInteractionMetadata().getShares();
        reel.score = dto.getInteractionMetadata().getScore();
        reel.mediaUrl = dto.getStaticMetadata().getMediaUrl();
        reel.thumbnailUrl = dto.getStaticMetadata().getThumbnailUrl();
        return reel;
    }

    /**
     * Convert ML response to CategoryBatchResponse.
     */
    private CategoryBatchResponse convertToResponse(MLBatchResponse mlResponse, CategoryBatchRequest request) {
        List<CategoryBatchResponse.RankedReelDto> rankedReels = mlResponse.rankedReels.stream()
            .map(this::toRankedReelDto)
            .collect(Collectors.toList());

        return new CategoryBatchResponse(
            request.getCategory(),
            rankedReels,
            request.getBatchNumber(),
            request.getTotalBatches()
        );
    }

    private CategoryBatchResponse.RankedReelDto toRankedReelDto(MLReelDto ml) {
        CategoryBatchResponse.RankedReelDto dto = new CategoryBatchResponse.RankedReelDto();
        dto.setId(ml.id);
        dto.setTitle(ml.title);
        dto.setDescription(ml.description);
        dto.setCreatorId(ml.creatorId);
        dto.setCategory(ml.category);
        dto.setViews(ml.views);
        dto.setLikes(ml.likes);
        dto.setWatchTime(ml.watchTime);
        dto.setShares(ml.shares);
        dto.setScore(ml.score);
        dto.setMediaUrl(ml.mediaUrl);
        dto.setThumbnailUrl(ml.thumbnailUrl);
        return dto;
    }

    /**
     * Send a post batch to ML model for ranking.
     *
     * @param request The batch request containing posts and params
     * @return Response with ranked posts or fallback if ML call fails
     */
    public com.pm.feedservice.application.dto.PostBatchResponse rankPostBatch(
            com.pm.feedservice.application.dto.PostBatchRequest request) {
        if (request == null || request.getPosts() == null || request.getPosts().isEmpty()) {
            return new com.pm.feedservice.application.dto.PostBatchResponse(
                request != null ? request.getCategory() : "unknown",
                List.of(), 0, 0);
        }

        log.debug("Sending post batch {}/{} for category {} with {} posts to ML model",
                 request.getBatchNumber(), request.getTotalBatches(),
                 request.getCategory(), request.size());

        try {
            MLPostBatchRequest mlRequest = createMLPostRequest(request);

            MLPostBatchResponse mlResponse = webClient.post()
                .uri("/rank/posts/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(mlRequest))
                .retrieve()
                .bodyToMono(MLPostBatchResponse.class)
                .blockOptional()
                .orElse(null);

            if (mlResponse != null && mlResponse.rankedPosts != null) {
                log.debug("ML model returned {} ranked posts for category {}",
                         mlResponse.rankedPosts.size(), request.getCategory());
                return convertToPostResponse(mlResponse, request);
            } else {
                log.warn("ML model returned null response for posts, using fallback ranking");
                return fallbackRankPosts(request);
            }

        } catch (Exception e) {
            log.warn("ML model call failed for post category {}: {}, using fallback",
                    request.getCategory(), e.getMessage());
            return fallbackRankPosts(request);
        }
    }

    /**
     * Create ML-compatible request from post batch request.
     */
    private MLPostBatchRequest createMLPostRequest(com.pm.feedservice.application.dto.PostBatchRequest request) {
        List<MLPostDto> mlPosts = request.getPosts().stream()
            .map(this::toMLPost)
            .collect(Collectors.toList());

        MLBoxParams mlParams = new MLBoxParams(
            request.getBoxParams().getWViews(),
            request.getBoxParams().getWLikes(),
            request.getBoxParams().getWWatchTime(),
            request.getBoxParams().getWShares()
        );

        return new MLPostBatchRequest(
            request.getCategory(),
            mlPosts,
            mlParams,
            request.getBatchNumber(),
            request.getTotalBatches()
        );
    }

    private MLPostDto toMLPost(com.pm.feedservice.application.dto.PostMetadataDto dto) {
        return new MLPostDto(
            dto.getId(),
            dto.getTitle(),
            dto.getContent(),
            dto.getPostType(),
            dto.getImageCount(),
            dto.getHashtagCount(),
            dto.getViews(),
            dto.getLikes(),
            dto.getShares(),
            dto.getComments()
        );
    }

    /**
     * Convert ML response to PostBatchResponse.
     */
    private com.pm.feedservice.application.dto.PostBatchResponse convertToPostResponse(
            MLPostBatchResponse mlResponse, com.pm.feedservice.application.dto.PostBatchRequest request) {
        List<com.pm.feedservice.application.dto.PostMetadataDto> rankedPosts = mlResponse.rankedPosts.stream()
            .map(this::toPostMetadataDto)
            .collect(Collectors.toList());

        return new com.pm.feedservice.application.dto.PostBatchResponse(
            request.getCategory(),
            rankedPosts,
            request.getBatchNumber(),
            request.getTotalBatches()
        );
    }

    private com.pm.feedservice.application.dto.PostMetadataDto toPostMetadataDto(MLPostDto ml) {
        com.pm.feedservice.application.dto.PostMetadataDto dto = new com.pm.feedservice.application.dto.PostMetadataDto();
        dto.setId(ml.id);
        dto.setTitle(ml.title);
        dto.setContent(ml.content);
        dto.setPostType(ml.postType);
        dto.setImageCount(ml.imageCount);
        dto.setHashtagCount(ml.hashtagCount);
        dto.setViews(ml.views);
        dto.setLikes(ml.likes);
        dto.setShares(ml.shares);
        dto.setComments(ml.comments);
        dto.setScore(ml.score);
        return dto;
    }

    /**
     * Fallback ranking for posts when ML model is unavailable.
     * Uses weighted scoring based on box params.
     */
    private com.pm.feedservice.application.dto.PostBatchResponse fallbackRankPosts(
            com.pm.feedservice.application.dto.PostBatchRequest request) {
        List<com.pm.feedservice.application.dto.PostMetadataDto> posts = request.getPosts();
        BoxParams p = request.getBoxParams();

        // Find max values for normalization
        long maxViews = posts.stream().mapToLong(r -> r.getViews()).max().orElse(1);
        long maxLikes = posts.stream().mapToLong(r -> r.getLikes()).max().orElse(1);
        long maxShares = posts.stream().mapToLong(r -> r.getShares()).max().orElse(1);
        long maxComments = posts.stream().mapToLong(r -> r.getComments()).max().orElse(1);

        List<com.pm.feedservice.application.dto.PostMetadataDto> scored = new ArrayList<>(posts.size());

        for (com.pm.feedservice.application.dto.PostMetadataDto dto : posts) {
            double score = p.getWViews() * ((double) dto.getViews() / maxViews)
                         + p.getWLikes() * ((double) dto.getLikes() / maxLikes)
                         + p.getWShares() * ((double) dto.getShares() / maxShares)
                         + p.getWWatchTime() * ((double) dto.getComments() / maxComments); // Use comments as engagement metric

            com.pm.feedservice.application.dto.PostMetadataDto ranked = new com.pm.feedservice.application.dto.PostMetadataDto();
            ranked.setId(dto.getId());
            ranked.setTitle(dto.getTitle());
            ranked.setContent(dto.getContent());
            ranked.setCreatorId(dto.getCreatorId());
            ranked.setPostType(dto.getPostType());
            ranked.setImageCount(dto.getImageCount());
            ranked.setHashtagCount(dto.getHashtagCount());
            ranked.setCategory(dto.getCategory());
            ranked.setViews(dto.getViews());
            ranked.setLikes(dto.getLikes());
            ranked.setShares(dto.getShares());
            ranked.setComments(dto.getComments());
            ranked.setScore(score);

            scored.add(ranked);
        }

        // Sort by score descending
        scored.sort(Comparator.comparingDouble(com.pm.feedservice.application.dto.PostMetadataDto::getScore).reversed());

        return new com.pm.feedservice.application.dto.PostBatchResponse(
            request.getCategory(),
            scored,
            request.getBatchNumber(),
            request.getTotalBatches()
        );
    }

    /**
     * Fallback ranking when ML model is unavailable.
     * Uses weighted scoring based on box params.
     */
    private CategoryBatchResponse fallbackRank(CategoryBatchRequest request) {
        List<ReelMetadataDto> reels = request.getReels();
        BoxParams p = request.getBoxParams();

        // Find max values for normalization
        long maxViews = reels.stream().mapToLong(r -> r.getInteractionMetadata().getViews()).max().orElse(1);
        long maxLikes = reels.stream().mapToLong(r -> r.getInteractionMetadata().getLikes()).max().orElse(1);
        long maxWatch = reels.stream().mapToLong(r -> r.getInteractionMetadata().getWatchTime()).max().orElse(1);
        long maxShares = reels.stream().mapToLong(r -> r.getInteractionMetadata().getShares()).max().orElse(1);

        List<CategoryBatchResponse.RankedReelDto> scored = new ArrayList<>(reels.size());

        for (ReelMetadataDto dto : reels) {
            double score = p.getWViews() * ((double) dto.getInteractionMetadata().getViews() / maxViews)
                         + p.getWLikes() * ((double) dto.getInteractionMetadata().getLikes() / maxLikes)
                         + p.getWWatchTime() * ((double) dto.getInteractionMetadata().getWatchTime() / maxWatch)
                         + p.getWShares() * ((double) dto.getInteractionMetadata().getShares() / maxShares);

            CategoryBatchResponse.RankedReelDto ranked = new CategoryBatchResponse.RankedReelDto();
            ranked.setId(dto.getStaticMetadata().getId());
            ranked.setTitle(dto.getStaticMetadata().getTitle());
            ranked.setDescription(dto.getStaticMetadata().getDescription());
            ranked.setCreatorId(dto.getStaticMetadata().getCreatorId());
            ranked.setCategory(dto.getStaticMetadata().getCategory());
            ranked.setViews(dto.getInteractionMetadata().getViews());
            ranked.setLikes(dto.getInteractionMetadata().getLikes());
            ranked.setWatchTime(dto.getInteractionMetadata().getWatchTime());
            ranked.setShares(dto.getInteractionMetadata().getShares());
            ranked.setScore(score);
            ranked.setMediaUrl(dto.getStaticMetadata().getMediaUrl());
            ranked.setThumbnailUrl(dto.getStaticMetadata().getThumbnailUrl());

            scored.add(ranked);
        }

        // Sort by score descending
        scored.sort(Comparator.comparingDouble(CategoryBatchResponse.RankedReelDto::getScore).reversed());

        return new CategoryBatchResponse(
            request.getCategory(),
            scored,
            request.getBatchNumber(),
            request.getTotalBatches()
        );
    }

    // DTOs for ML communication

    private static class MLBatchRequest {
        public String category;
        public List<MLReelDto> reels;
        public MLBoxParams boxParams;
        public int batchNumber;
        public int totalBatches;

        public MLBatchRequest(String category, List<MLReelDto> reels, MLBoxParams boxParams,
                              int batchNumber, int totalBatches) {
            this.category = category;
            this.reels = reels;
            this.boxParams = boxParams;
            this.batchNumber = batchNumber;
            this.totalBatches = totalBatches;
        }
    }

    private static class MLBatchResponse {
        @com.fasterxml.jackson.annotation.JsonProperty("category")
        public String category;

        @com.fasterxml.jackson.annotation.JsonProperty("ranked_reels")
        public List<MLReelDto> rankedReels;

        @com.fasterxml.jackson.annotation.JsonProperty("batch_number")
        public int batchNumber;

        @com.fasterxml.jackson.annotation.JsonProperty("total_batches")
        public int totalBatches;
    }

    private static class MLReelDto {
        public String id;
        public String title;
        public String description;
        public String creatorId;
        public long views;
        public long likes;
        public long watchTime;
        public long shares;
        public String category;
        public double score;
        public String mediaUrl;
        public String thumbnailUrl;
    }

    private static class MLBoxParams {
        public double wViews;
        public double wLikes;
        public double wWatchTime;
        public double wShares;

        public MLBoxParams(double wViews, double wLikes, double wWatchTime, double wShares) {
            this.wViews = wViews;
            this.wLikes = wLikes;
            this.wWatchTime = wWatchTime;
            this.wShares = wShares;
        }
    }

    /**
     * ML request for post batch.
     */
    private static class MLPostBatchRequest {
        public String category;
        public List<MLPostDto> posts;
        public MLBoxParams boxParams;
        public int batchNumber;
        public int totalBatches;

        public MLPostBatchRequest(String category, List<MLPostDto> posts, MLBoxParams boxParams,
                                 int batchNumber, int totalBatches) {
            this.category = category;
            this.posts = posts;
            this.boxParams = boxParams;
            this.batchNumber = batchNumber;
            this.totalBatches = totalBatches;
        }
    }

    /**
     * ML response for post batch.
     */
    private static class MLPostBatchResponse {
        public String category;
        public List<MLPostDto> rankedPosts;
        public int batchNumber;
        public int totalBatches;
    }

    /**
     * Post DTO for ML model.
     */
    private static class MLPostDto {
        public String id;
        public String title;
        public String content;
        public String postType;
        public int imageCount;
        public int hashtagCount;
        public long views;
        public long likes;
        public long shares;
        public long comments;
        public double score;

        public MLPostDto() {
        }

        public MLPostDto(String id, String title, String content, String postType,
                        int imageCount, int hashtagCount, long views, long likes,
                        long shares, long comments) {
            this.id = id;
            this.title = title;
            this.content = content;
            this.postType = postType;
            this.imageCount = imageCount;
            this.hashtagCount = hashtagCount;
            this.views = views;
            this.likes = likes;
            this.shares = shares;
            this.comments = comments;
            this.score = 0.0;
        }
    }
}

