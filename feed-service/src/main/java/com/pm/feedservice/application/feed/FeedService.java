package com.pm.feedservice.application.feed;

import com.pm.feedservice.application.dto.UserMetadataDto;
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
import java.util.stream.Collectors;

/**
 * Core feed service orchestrating the ranking flow with batch processing.
 *
 * Architecture Flow:
 * 1. Fetch user metadata (user ID, category weights) from user-service
 * 2. Fetch reel metadata from media-service in batches by category
 * - Static metadata: title, description, creator, URLs
 * - Interaction metadata: views, likes, shares, watch time
 * 3. Send batches category-wise (one by one) to ML model
 * 4. ML model returns ranked reels for each category
 * 5. Select reels from each category based on user's category weights
 * 6. Merge into final global feed
 */
@Service
public class FeedService {
    private static final Logger log = LoggerFactory.getLogger(FeedService.class);

    // Configuration
    private static final int REELS_PER_CATEGORY = 100;

    private final FeedAssembler feedAssembler;
    private final FeedRankingService rankingService;
    private final MLModelClient mlModelClient;
    private final MediaServiceClient mediaServiceClient;
    private final UserServiceClient userServiceClient;
    private final CategoryWeightsStore categoryWeightsStore;
    private final BatchProcessingService batchProcessingService;

    public FeedService(FeedAssembler feedAssembler, FeedRankingService rankingService, MLModelClient mlModelClient,
            MediaServiceClient mediaServiceClient, UserServiceClient userServiceClient,
            CategoryWeightsStore categoryWeightsStore, BatchProcessingService batchProcessingService) {
        this.feedAssembler = feedAssembler;
        this.rankingService = rankingService;
        this.mlModelClient = mlModelClient;
        this.mediaServiceClient = mediaServiceClient;
        this.userServiceClient = userServiceClient;
        this.categoryWeightsStore = categoryWeightsStore;
        this.batchProcessingService = batchProcessingService;
    }

    /**
     * Get a personalized ranked feed for a user.
     *
     * Flow:
     * 1. Fetch user metadata (ID + category weights) from user-service
     * 2. Fetch reel metadata by category from media-service (WAITS for ALL
     * categories)
     * 3. Process batches category-wise through ML model
     * 4. Select reels based on category weights
     * 5. Return final merged feed
     */
    public List<Reel> getFeed(String userId, int count) {
        long overallStart = System.currentTimeMillis();
        log.info("========== FEED GENERATION START for user {} (count={}) ==========", userId, count);

        // Step 1: Fetch user metadata from user-service
        log.info("Step 1/5: Fetching user metadata from user-service...");
        UserMetadataDto userMetadata = userServiceClient.fetchUserMetadata(userId);
        log.info("Step 1/5: ✓ User metadata fetched. {} categories with weights",
                userMetadata.categoryWeights() != null ? userMetadata.categoryWeights().size() : 0);

        // Step 2: Fetch reel metadata by category from media-service
        // THIS WAITS FOR ALL CATEGORIES TO BE FETCHED BEFORE PROCEEDING
        log.info("Step 2/5: Fetching reels by category from media-service (WILL WAIT FOR ALL)...");
        Map<String, List<Reel>> reelsByCategory = fetchReelsByCategory();

        if (reelsByCategory.isEmpty()) {
            log.warn("Step 2/5: No reels found from media service, using generated candidates");
            List<Reel> candidates = generateCandidateReels(userId, count * 3);
            reelsByCategory = feedAssembler.organizeByCategory(candidates);
        }

        int totalReels = reelsByCategory.values().stream().mapToInt(List::size).sum();
        log.info("Step 2/5: ✓ ALL categories fetched. {} total reels across {} categories",
                totalReels, reelsByCategory.size());

        // Step 3 & 4: Process batches category-wise through ML model and get ranked
        // results
        log.info("Step 3-4/5: Processing batches through ML model (category by category)...");
        Map<String, List<Reel>> rankedByCategory = batchProcessingService.processInBatches(
                reelsByCategory, userMetadata, count);
        log.info("Step 3-4/5: ✓ ML ranking complete for {} categories", rankedByCategory.size());

        // Step 5: Select reels from ranked categories based on user's category weights
        log.info("Step 5/5: Selecting and interleaving reels based on category weights...");
        List<Reel> selectedReels = batchProcessingService.selectByWeights(
                rankedByCategory, userMetadata, count);

        long elapsed = System.currentTimeMillis() - overallStart;
        log.info("========== FEED GENERATION COMPLETE for user {} in {} ms. Final feed: {} reels ==========",
                userId, elapsed, selectedReels.size());

        return selectedReels;
    }

    /**
     * Legacy method: Get feed using the old flow (for backward compatibility).
     * Uses the original weighted merge approach.
     */
    public List<Reel> getFeedLegacy(String userId, int count) {
        // Try fetching candidates from Media Service by categories; if unavailable,
        // fallback to local generation
        List<Reel> candidates = fetchCandidatesFromMedia(count * 3);
        if (candidates.isEmpty()) {
            candidates = generateCandidateReels(userId, count * 3);
        }
        if (candidates.isEmpty())
            return List.of();

        // Split by category into boxes and get defaults
        List<FeedAssembler.CategoryBox> boxes = feedAssembler.splitIntoBoxes(candidates);
        if (boxes.isEmpty())
            return List.of();

        // Fetch user category weights from user-service (JSONB-backed). Safe fallback
        // to empty/uniform.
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
     * Fetch reels organized by category from media-service.
     * Each category gets a batch of reels with both static and interaction
     * metadata.
     *
     * IMPORTANT: This method WAITS until ALL categories are fetched before
     * returning.
     * It fetches categories sequentially to avoid overwhelming the media service
     * and ensures all data is ready before proceeding to ML ranking.
     */
    private Map<String, List<Reel>> fetchReelsByCategory() {
        log.info("Starting to fetch reels for {} categories. Will wait for ALL to complete.",
                FeedAssembler.CATEGORIES.size());

        long startTime = System.currentTimeMillis();

        // Use LinkedHashMap to preserve category order
        Map<String, List<Reel>> reelsByCategory = new LinkedHashMap<>();

        // Track fetch progress
        int fetchedCount = 0;
        int totalCategories = FeedAssembler.CATEGORIES.size();

        // Fetch each category SEQUENTIALLY and WAIT for each to complete
        for (String category : FeedAssembler.CATEGORIES) {
            fetchedCount++;
            log.debug("Fetching category {}/{}: {}", fetchedCount, totalCategories, category);

            try {
                // This call blocks until the category reels are fetched
                List<Reel> categoryReels = mediaServiceClient.fetchByCategory(category, 0, REELS_PER_CATEGORY);

                if (!categoryReels.isEmpty()) {
                    reelsByCategory.put(category, categoryReels);
                    log.debug("✓ Fetched {} reels for category {} ({}/{})",
                            categoryReels.size(), category, fetchedCount, totalCategories);
                } else {
                    log.debug("✗ No reels found for category {} ({}/{})",
                            category, fetchedCount, totalCategories);
                }
            } catch (Exception e) {
                log.warn("Failed to fetch reels for category {}: {}", category, e.getMessage());
                // Continue with other categories, don't fail the whole process
            }
        }

        long elapsed = System.currentTimeMillis() - startTime;
        int totalReels = reelsByCategory.values().stream().mapToInt(List::size).sum();

        log.info("✅ COMPLETED: Fetched ALL {} categories in {} ms. Total reels: {} across {} categories with data",
                totalCategories, elapsed, totalReels, reelsByCategory.size());

        return reelsByCategory;
    }

    /**
     * Prefer getting candidates from Media Service for known categories.
     * Fetches 100 reels per category to ensure sufficient variety for ML ranking.
     */
    private List<Reel> fetchCandidatesFromMedia(int approx) {
        int perCategory = 100; // Fixed: Fetch 100 reels per category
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
