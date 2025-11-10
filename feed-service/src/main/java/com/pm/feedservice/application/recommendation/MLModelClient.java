package com.pm.feedservice.application.recommendation;

import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.domain.feed.BoxParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Client for the Python ML ranking service.
 * POST {baseUrl}/rank with body { reels: [...], boxParams: {...} } -> List<Reel>
 */
@Component
public class MLModelClient {
    private static final Logger log = LoggerFactory.getLogger(MLModelClient.class);

    private final WebClient webClient;

    public MLModelClient(@Qualifier("mlWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public List<Reel> rankReels(List<Reel> reels, BoxParams params) {
        if (reels == null || reels.isEmpty()) return List.of();

        try {
            Mono<List<Reel>> call = webClient.post()
                    .uri("/rank")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(BodyInserters.fromValue(new RankRequest(reels, params)))
                    .retrieve()
                    // Expect a wrapper object { "ranked_reels": [...] }
                    .bodyToMono(RankResponse.class)
                    .map(resp -> {
                        List<Reel> list = (resp != null && resp.rankedReels != null) ? resp.rankedReels : List.of();
                        return ensureScores(list, params);
                    });

            List<Reel> ranked = call.blockOptional().orElseGet(() -> fallbackRank(reels, params));
            log.debug("Python ML ranked {} reels", ranked.size());
            return ranked;
        } catch (Exception e) {
            log.warn("Python ML call failed. Falling back to local scoring: {}", e.getMessage());
            return fallbackRank(reels, params);
        }
    }

    private List<Reel> ensureScores(List<Reel> list, BoxParams params) {
        boolean missing = list.stream().anyMatch(r -> Double.compare(r.getScore(), 0.0) == 0);
        if (!missing) return list;
        return fallbackRank(list, params);
    }

    /**
     * Local fallback scoring using weighted, normalized features.
     */
    private List<Reel> fallbackRank(List<Reel> reels, BoxParams p) {
        long maxViews = reels.stream().mapToLong(Reel::getViews).max().orElse(1);
        long maxLikes = reels.stream().mapToLong(Reel::getLikes).max().orElse(1);
        long maxWatch = reels.stream().mapToLong(Reel::getWatchTime).max().orElse(1);
        long maxShares = reels.stream().mapToLong(Reel::getShares).max().orElse(1);

        List<Reel> scored = new ArrayList<>(reels.size());
        for (Reel r : reels) {
            double s = p.getWViews() * ((double) r.getViews() / maxViews)
                    + p.getWLikes() * ((double) r.getLikes() / maxLikes)
                    + p.getWWatchTime() * ((double) r.getWatchTime() / maxWatch)
                    + p.getWShares() * ((double) r.getShares() / maxShares);
            Reel copy = Reel.builder()
                    .id(r.getId())
                    .title(r.getTitle())
                    .views(r.getViews())
                    .likes(r.getLikes())
                    .watchTime(r.getWatchTime())
                    .shares(r.getShares())
                    .category(r.getCategory())
                    .score(s)
                    .build();
            scored.add(copy);
        }
        scored.sort(Comparator.comparingDouble(Reel::getScore).reversed());
        return scored;
    }

    // Simple request body DTO
    private record RankRequest(List<Reel> reels, BoxParams boxParams) {}

    // Response wrapper DTO matching FastAPI response { "ranked_reels": [...] }
    private static class RankResponse {
        @com.fasterxml.jackson.annotation.JsonProperty("ranked_reels")
        public List<Reel> rankedReels;
    }
}

