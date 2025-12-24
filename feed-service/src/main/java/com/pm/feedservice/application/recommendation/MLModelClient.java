package com.pm.feedservice.application.recommendation;

import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.domain.feed.BoxParams;
import com.pm.feedservice.infrastructure.external.MLModelHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Client for the Python ML ranking service.
 * Uses Spring HTTP Interface (MLModelHttpClient) instead of direct WebClient calls.
 */
@Component
public class MLModelClient {
    private static final Logger log = LoggerFactory.getLogger(MLModelClient.class);

    private final MLModelHttpClient httpClient;

    public MLModelClient(MLModelHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public List<Reel> rankReels(List<Reel> reels, BoxParams params) {
        if (reels == null || reels.isEmpty()) return List.of();

        try {
            MLModelHttpClient.RankRequest request = new MLModelHttpClient.RankRequest(reels, params);
            MLModelHttpClient.RankResponse resp = httpClient.rankReels(request);

            List<Reel> ranked = (resp != null && resp.rankedReels() != null)
                    ? ensureScores(resp.rankedReels(), params)
                    : fallbackRank(reels, params);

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
}
