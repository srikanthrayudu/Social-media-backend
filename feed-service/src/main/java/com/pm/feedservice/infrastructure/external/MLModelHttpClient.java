package com.pm.feedservice.infrastructure.external;

import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.domain.feed.BoxParams;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;

/**
 * Declarative HTTP client for ML model service using Spring's @HttpExchange.
 * This is the modern replacement for imperative WebClient calls.
 *
 * Note: The ML model returns snake_case JSON (e.g., "ranked_reels").
 * Jackson 3 is configured with SNAKE_CASE naming strategy in JacksonConfig
 * to automatically map ranked_reels -> rankedReels.
 */
@HttpExchange
public interface MLModelHttpClient {

    /**
     * Rank reels using ML model.
     */
    @PostExchange("/rank")
    RankResponse rankReels(@RequestBody RankRequest request);

    /**
     * Rank a batch of reels for a category.
     */
    @PostExchange("/rank/batch")
    MLBatchResponse rankBatch(@RequestBody MLBatchRequest request);

    /**
     * Request DTO for ranking reels.
     */
    record RankRequest(List<Reel> reels, BoxParams boxParams) {}

    /**
     * Response DTO for ranked reels.
     * Field rankedReels maps to JSON "ranked_reels" via SNAKE_CASE naming strategy.
     */
    record RankResponse(List<Reel> rankedReels) {}

    /**
     * Request DTO for batch ranking.
     */
    record MLBatchRequest(
            String category,
            List<MLReelDto> reels,
            MLBoxParams boxParams,
            int batchNumber,
            int totalBatches
    ) {}

    /**
     * Response DTO for batch ranking.
     * Field rankedReels maps to JSON "ranked_reels" via SNAKE_CASE naming strategy.
     */
    record MLBatchResponse(List<MLReelDto> rankedReels) {}

    /**
     * DTO for reel data sent to ML model.
     */
    record MLReelDto(
            String id,
            String title,
            String description,
            String creatorId,
            long views,
            long likes,
            long watchTime,
            long shares,
            String category,
            double score,
            String mediaUrl,
            String thumbnailUrl
    ) {}

    /**
     * DTO for box parameters sent to ML model.
     */
    record MLBoxParams(
            double wViews,
            double wLikes,
            double wWatchTime,
            double wShares
    ) {}
}
