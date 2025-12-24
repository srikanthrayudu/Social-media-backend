package com.pm.feedservice.application.feed;

import com.pm.feedservice.application.dto.CategoryBatchRequest;
import com.pm.feedservice.application.dto.CategoryBatchResponse;
import com.pm.feedservice.application.dto.ReelMetadataDto;
import com.pm.feedservice.domain.feed.BoxParams;
import com.pm.feedservice.infrastructure.external.MLModelHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ML Model client for batch processing of reels by category.
 * Uses Spring HTTP Interface (MLModelHttpClient) instead of direct WebClient calls.
 */
@Component
public class BatchMLModelClient {
    private static final Logger log = LoggerFactory.getLogger(BatchMLModelClient.class);

    private final MLModelHttpClient httpClient;

    public BatchMLModelClient(MLModelHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    /**
     * Send a category batch to ML model for ranking.
     *
     * @param request The batch request containing reels and params
     * @return Response with ranked reels or fallback if ML call fails
     */
    public CategoryBatchResponse rankBatch(CategoryBatchRequest request) {
        if (request == null || request.reels() == null || request.reels().isEmpty()) {
            return new CategoryBatchResponse(request != null ? request.category() : "unknown",
                    List.of(), 0, 0);
        }

        log.debug("Sending batch {}/{} for category {} with {} reels to ML model",
                request.batchNumber(), request.totalBatches(),
                request.category(), request.size());

        try {
            MLModelHttpClient.MLBatchRequest mlRequest = createMLRequest(request);
            MLModelHttpClient.MLBatchResponse mlResponse = httpClient.rankBatch(mlRequest);

            if (mlResponse != null && mlResponse.rankedReels() != null) {
                log.debug("ML model returned {} ranked reels for category {}",
                        mlResponse.rankedReels().size(), request.category());
                return convertToResponse(mlResponse, request);
            } else {
                log.warn("ML model returned null response, using fallback ranking");
                return fallbackRank(request);
            }

        } catch (Exception e) {
            log.warn("ML model call failed for category {}: {}, using fallback",
                    request.category(), e.getMessage());
            return fallbackRank(request);
        }
    }

    /**
     * Create ML-compatible request from batch request.
     */
    private MLModelHttpClient.MLBatchRequest createMLRequest(CategoryBatchRequest request) {
        List<MLModelHttpClient.MLReelDto> mlReels = request.reels().stream()
                .map(this::toMLReel)
                .collect(Collectors.toList());

        MLModelHttpClient.MLBoxParams mlParams = new MLModelHttpClient.MLBoxParams(
                request.boxParams().wViews(),
                request.boxParams().wLikes(),
                request.boxParams().wWatchTime(),
                request.boxParams().wShares());

        return new MLModelHttpClient.MLBatchRequest(
                request.category(),
                mlReels,
                mlParams,
                request.batchNumber(),
                request.totalBatches());
    }

    private MLModelHttpClient.MLReelDto toMLReel(ReelMetadataDto dto) {
        return new MLModelHttpClient.MLReelDto(
                dto.staticMetadata().id(),
                dto.staticMetadata().title(),
                dto.staticMetadata().description(),
                dto.staticMetadata().creatorId(),
                dto.interactionMetadata().views(),
                dto.interactionMetadata().likes(),
                dto.interactionMetadata().watchTime(),
                dto.interactionMetadata().shares(),
                dto.staticMetadata().category(),
                dto.interactionMetadata().score(),
                dto.staticMetadata().mediaUrl(),
                dto.staticMetadata().thumbnailUrl());
    }

    /**
     * Convert ML response to CategoryBatchResponse.
     */
    private CategoryBatchResponse convertToResponse(MLModelHttpClient.MLBatchResponse mlResponse, CategoryBatchRequest request) {
        List<CategoryBatchResponse.RankedReelDto> rankedReels = mlResponse.rankedReels().stream()
                .map(this::toRankedReelDto)
                .collect(Collectors.toList());

        return new CategoryBatchResponse(
                request.category(),
                rankedReels,
                request.batchNumber(),
                request.totalBatches());
    }

    private CategoryBatchResponse.RankedReelDto toRankedReelDto(MLModelHttpClient.MLReelDto ml) {
        return new CategoryBatchResponse.RankedReelDto(
                ml.id(),
                ml.title(),
                ml.description(),
                ml.creatorId(),
                ml.views(),
                ml.likes(),
                ml.watchTime(),
                ml.shares(),
                ml.category(),
                ml.score(),
                ml.mediaUrl(),
                ml.thumbnailUrl());
    }

    /**
     * Fallback ranking when ML model is unavailable.
     * Uses weighted scoring based on box params.
     */
    private CategoryBatchResponse fallbackRank(CategoryBatchRequest request) {
        List<ReelMetadataDto> reels = request.reels();
        BoxParams p = request.boxParams();

        // Find max values for normalization
        long maxViews = reels.stream().mapToLong(r -> r.interactionMetadata().views()).max().orElse(1);
        long maxLikes = reels.stream().mapToLong(r -> r.interactionMetadata().likes()).max().orElse(1);
        long maxWatch = reels.stream().mapToLong(r -> r.interactionMetadata().watchTime()).max().orElse(1);
        long maxShares = reels.stream().mapToLong(r -> r.interactionMetadata().shares()).max().orElse(1);

        List<CategoryBatchResponse.RankedReelDto> scored = new ArrayList<>(reels.size());

        for (ReelMetadataDto dto : reels) {
            double score = p.wViews() * ((double) dto.interactionMetadata().views() / maxViews)
                    + p.wLikes() * ((double) dto.interactionMetadata().likes() / maxLikes)
                    + p.wWatchTime() * ((double) dto.interactionMetadata().watchTime() / maxWatch)
                    + p.wShares() * ((double) dto.interactionMetadata().shares() / maxShares);

            CategoryBatchResponse.RankedReelDto ranked = new CategoryBatchResponse.RankedReelDto(
                    dto.staticMetadata().id(),
                    dto.staticMetadata().title(),
                    dto.staticMetadata().description(),
                    dto.staticMetadata().creatorId(),
                    dto.interactionMetadata().views(),
                    dto.interactionMetadata().likes(),
                    dto.interactionMetadata().watchTime(),
                    dto.interactionMetadata().shares(),
                    dto.staticMetadata().category(),
                    score,
                    dto.staticMetadata().mediaUrl(),
                    dto.staticMetadata().thumbnailUrl());

            scored.add(ranked);
        }

        // Sort by score descending
        scored.sort(Comparator.comparingDouble(CategoryBatchResponse.RankedReelDto::score).reversed());

        return new CategoryBatchResponse(
                request.category(),
                scored,
                request.batchNumber(),
                request.totalBatches());
    }
}
