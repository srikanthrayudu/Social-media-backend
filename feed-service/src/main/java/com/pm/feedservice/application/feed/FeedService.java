package com.pm.feedservice.application.feed;

import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.domain.feed.BoxParams;
import com.pm.feedservice.application.recommendation.MLModelClient;
import com.pm.feedservice.infrastructure.external.MediaServiceClient;
import com.pm.feedservice.infrastructure.external.UserServiceClient;
import com.pm.feedservice.infrastructure.cache.CategoryWeightsStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Core feed service orchestrating the ranking flow.
 * 1) Generate/fetch candidate reels
 * 2) Split into category boxes
 * 3) Send to Python ML for ranking per box (with fallback)
 * 4) Merge results into a final feed
 */
@Service
public class FeedService {
    private static final Logger log = LoggerFactory.getLogger(FeedService.class);

    private final FeedAssembler feedAssembler;
    private final FeedRankingService rankingService;
    private final MLModelClient mlModelClient;
    private final MediaServiceClient mediaServiceClient;
    private final UserServiceClient userServiceClient;
    private final CategoryWeightsStore categoryWeightsStore;

    public FeedService(FeedAssembler feedAssembler, FeedRankingService rankingService, MLModelClient mlModelClient,
                      MediaServiceClient mediaServiceClient, UserServiceClient userServiceClient,
                      CategoryWeightsStore categoryWeightsStore) {
        this.feedAssembler = feedAssembler;
        this.rankingService = rankingService;
        this.mlModelClient = mlModelClient;
        this.mediaServiceClient = mediaServiceClient;
        this.userServiceClient = userServiceClient;
        this.categoryWeightsStore = categoryWeightsStore;
    }

    /**
     * Get a ranked feed for a user.
     */
    public List<Reel> getFeed(String userId, int count) {
        // Try fetching candidates from Media Service by categories; if unavailable, fallback to local generation
        List<Reel> candidates = fetchCandidatesFromMedia(count * 3);
        if (candidates.isEmpty()) {
            candidates = generateCandidateReels(userId, count * 3);
        }
        if (candidates.isEmpty()) return List.of();

        // Split by category into boxes and get defaults
        List<FeedAssembler.CategoryBox> boxes = feedAssembler.splitIntoBoxes(candidates);
        if (boxes.isEmpty()) return List.of();

        // Fetch user category weights from user-service (JSONB-backed). Safe fallback to empty/uniform.
        Map<String, Double> userWeights = userServiceClient.fetchCategoryWeights(userId);

        // Rank each box via ML service
        Map<String, List<Reel>> rankedByCategory = new LinkedHashMap<>();
        for (FeedAssembler.CategoryBox box : boxes) {
            List<Reel> ranked = mlModelClient.rankReels(box.getReels(), box.getBoxParams());
            rankedByCategory.put(box.getCategory(), ranked);
            log.debug("Ranked {} items for category {}", ranked.size(), box.getCategory());
        }

        // Merge ranked lists using a weighted strategy based on user category weights
        List<Reel> merged = rankingService.weightedMerge(rankedByCategory, userWeights, count);
        log.info("Merged final feed of {} reels for user {}", merged.size(), userId);
        return merged;
    }

    /**
     * Prefer getting candidates from Media Service for known categories.
     * Fetches 100 reels per category to ensure sufficient variety for ML ranking.
     */
    private List<Reel> fetchCandidatesFromMedia(int approx) {
        int perCategory = 100;  // Fixed: Fetch 100 reels per category
        List<Reel> all = new ArrayList<>(FeedAssembler.CATEGORIES.size() * perCategory);
        for (String c : FeedAssembler.CATEGORIES) {
            List<Reel> list = mediaServiceClient.fetchByCategory(c, 0, perCategory);
            all.addAll(list);
            log.debug("Fetched {} reels for category {}", list.size(), c);
        }
        log.info("Fetched {} total candidate reels from {} categories", all.size(), FeedAssembler.CATEGORIES.size());
        return all;
    }

    /**
     * MVP candidate generation without a database.
     */
    private List<Reel> generateCandidateReels(String userId, int n) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        List<Reel> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            String category = FeedAssembler.CATEGORIES.get(rnd.nextInt(FeedAssembler.CATEGORIES.size()));
            long views = rnd.nextLong(1_000, 1_000_000);
            long likes = rnd.nextLong(0, Math.max(1, views / 10));
            long watch = rnd.nextLong(5, 120); // seconds watched on average
            long shares = rnd.nextLong(0, Math.max(1, likes / 5 + 1));

            Reel reel = Reel.builder()
                    .id(userId + "-r" + i)
                    .title("Reel #" + i + " (" + category + ")")
                    .views(views)
                    .likes(likes)
                    .watchTime(watch)
                    .shares(shares)
                    .category(category)
                    .score(0.0)
                    .build();
            list.add(reel);
        }
        log.debug("Generated {} candidate reels for user {}", list.size(), userId);
        return list;
    }
}

