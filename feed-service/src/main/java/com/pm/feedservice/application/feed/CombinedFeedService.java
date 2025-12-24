package com.pm.feedservice.application.feed;

import com.pm.feedservice.application.dto.UserMetadataDto;
import com.pm.feedservice.domain.content.FeedItem;
import com.pm.feedservice.domain.content.Post;
import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.infrastructure.external.MediaServiceClient;
import com.pm.feedservice.infrastructure.external.UserServiceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for generating combined feeds with both reels and posts.
 * Handles home page feed with mixed content types.
 */
@Service
public class CombinedFeedService {
    private static final Logger log = LoggerFactory.getLogger(CombinedFeedService.class);

    // Configuration - content mix ratio
    private static final double REEL_RATIO = 0.6;  // 60% reels
    private static final double POST_RATIO = 0.4;  // 40% posts
    private static final int ITEMS_PER_CATEGORY = 100;

    private final MediaServiceClient mediaServiceClient;
    private final UserServiceClient userServiceClient;
    private final FeedAssembler feedAssembler;
    private final BatchProcessingService batchProcessingService;

    public CombinedFeedService(MediaServiceClient mediaServiceClient,
                              UserServiceClient userServiceClient,
                              FeedAssembler feedAssembler,
                              BatchProcessingService batchProcessingService) {
        this.mediaServiceClient = mediaServiceClient;
        this.userServiceClient = userServiceClient;
        this.feedAssembler = feedAssembler;
        this.batchProcessingService = batchProcessingService;
    }

    /**
     * Get a personalized combined feed with both reels and posts for the home page.
     *
     * Flow:
     * 1. Fetch user metadata (ID + category weights) from user-service
     * 2. Fetch reels and posts by category from media-service
     * 3. Rank reels through ML model
     * 4. Rank posts through ML model
     * 5. Combine ranked items into FeedItems
     * 6. Select and interleave based on category weights and content ratio
     * 7. Return final merged feed
     */
    public List<FeedItem> getCombinedFeed(String userId, int count) {
        long overallStart = System.currentTimeMillis();
        log.info("========== COMBINED FEED GENERATION START for user {} (count={}) ==========", userId, count);

        // Step 1: Fetch user metadata
        log.info("Step 1/7: Fetching user metadata from user-service...");
        UserMetadataDto userMetadata = userServiceClient.fetchUserMetadata(userId);
        log.info("Step 1/7: ✓ User metadata fetched. {} categories with weights",
                userMetadata.getCategoryWeights() != null ? userMetadata.getCategoryWeights().size() : 0);

        // Step 2: Fetch reels and posts by category
        log.info("Step 2/7: Fetching reels and posts by category from media-service...");
        Map<String, List<Reel>> reelsByCategory = fetchReelsByCategory();
        Map<String, List<Post>> postsByCategory = fetchPostsByCategory();

        int totalReels = reelsByCategory.values().stream().mapToInt(List::size).sum();
        int totalPosts = postsByCategory.values().stream().mapToInt(List::size).sum();
        log.info("Step 2/7: ✓ Fetched {} reels and {} posts across all categories", totalReels, totalPosts);

        // Step 3: Rank reels through ML model
        log.info("Step 3/7: Ranking reels through ML model...");
        Map<String, List<Reel>> rankedReelsByCategory = batchProcessingService.processInBatches(
            reelsByCategory, userMetadata, count
        );
        log.info("Step 3/7: ✓ ML ranking complete for reels in {} categories", rankedReelsByCategory.size());

        // Step 4: Rank posts through ML model
        log.info("Step 4/7: Ranking posts through ML model...");
        Map<String, List<Post>> rankedPostsByCategory = batchProcessingService.processPostsInBatches(
            postsByCategory, userMetadata, count
        );
        log.info("Step 4/7: ✓ ML ranking complete for posts in {} categories", rankedPostsByCategory.size());

        // Step 5: Combine ranked items into FeedItems
        log.info("Step 5/7: Combining ranked reels and posts into unified feed items...");
        List<FeedItem> combinedItems = combineIntoFeedItems(rankedReelsByCategory, rankedPostsByCategory);
        log.info("Step 5/7: ✓ Combined {} total feed items", combinedItems.size());

        // Step 6: Organize by category for weighted selection
        log.info("Step 6/7: Organizing feed items by category...");
        Map<String, List<FeedItem>> itemsByCategory = organizeFeedItemsByCategory(combinedItems);
        log.info("Step 6/7: ✓ Organized into {} categories", itemsByCategory.size());

        // Step 7: Select items based on category weights with content ratio
        log.info("Step 7/7: Selecting and interleaving items based on category weights...");
        List<FeedItem> selectedItems = selectByWeightsAndRatio(itemsByCategory, userMetadata, count);

        long elapsed = System.currentTimeMillis() - overallStart;
        log.info("========== COMBINED FEED GENERATION COMPLETE for user {} in {} ms. Final feed: {} items ==========",
                userId, elapsed, selectedItems.size());

        return selectedItems;
    }

    /**
     * Fetch reels organized by category from media-service.
     */
    private Map<String, List<Reel>> fetchReelsByCategory() {
        Map<String, List<Reel>> reelsByCategory = new LinkedHashMap<>();

        for (String category : FeedAssembler.CATEGORIES) {
            try {
                List<Reel> categoryReels = mediaServiceClient.fetchByCategory(category, 0, ITEMS_PER_CATEGORY);
                if (!categoryReels.isEmpty()) {
                    reelsByCategory.put(category, categoryReels);
                    log.debug("✓ Fetched {} reels for category {}", categoryReels.size(), category);
                }
            } catch (Exception e) {
                log.warn("Failed to fetch reels for category {}: {}", category, e.getMessage());
            }
        }

        return reelsByCategory;
    }

    /**
     * Fetch posts organized by category from media-service.
     */
    private Map<String, List<Post>> fetchPostsByCategory() {
        Map<String, List<Post>> postsByCategory = new LinkedHashMap<>();

        for (String category : FeedAssembler.CATEGORIES) {
            try {
                List<Post> categoryPosts = mediaServiceClient.fetchPostsByCategory(category, 0, ITEMS_PER_CATEGORY);
                if (!categoryPosts.isEmpty()) {
                    postsByCategory.put(category, categoryPosts);
                    log.debug("✓ Fetched {} posts for category {}", categoryPosts.size(), category);
                }
            } catch (Exception e) {
                log.warn("Failed to fetch posts for category {}: {}", category, e.getMessage());
            }
        }

        return postsByCategory;
    }

    /**
     * Combine reels and posts into unified FeedItem list.
     */
    private List<FeedItem> combineIntoFeedItems(Map<String, List<Reel>> reelsByCategory,
                                                 Map<String, List<Post>> postsByCategory) {
        List<FeedItem> combined = new ArrayList<>();

        // Add all reels as FeedItems
        for (List<Reel> reels : reelsByCategory.values()) {
            for (Reel reel : reels) {
                combined.add(FeedItem.fromReel(reel));
            }
        }

        // Add all posts as FeedItems
        for (List<Post> posts : postsByCategory.values()) {
            for (Post post : posts) {
                combined.add(FeedItem.fromPost(post));
            }
        }

        return combined;
    }

    /**
     * Organize feed items by their primary category.
     */
    private Map<String, List<FeedItem>> organizeFeedItemsByCategory(List<FeedItem> items) {
        return items.stream()
                .filter(item -> item.getCategory() != null)
                .collect(Collectors.groupingBy(
                        FeedItem::getCategory,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    /**
     * Select items based on category weights while maintaining content ratio (reels vs posts).
     * Uses ML-ranked items and selects top items by score from each category.
     */
    private List<FeedItem> selectByWeightsAndRatio(Map<String, List<FeedItem>> itemsByCategory,
                                                    UserMetadataDto userMetadata,
                                                    int count) {
        Map<String, Double> userWeights = userMetadata.getCategoryWeights();
        if (userWeights == null || userWeights.isEmpty()) {
            // Use uniform weights if none provided
            userWeights = new HashMap<>();
            double uniformWeight = 1.0 / FeedAssembler.CATEGORIES.size();
            for (String cat : FeedAssembler.CATEGORIES) {
                userWeights.put(cat, uniformWeight);
            }
        }

        // Normalize weights to sum to 1.0
        double totalWeight = userWeights.values().stream().mapToDouble(Double::doubleValue).sum();
        Map<String, Double> normalizedWeights = new HashMap<>();
        for (Map.Entry<String, Double> entry : userWeights.entrySet()) {
            normalizedWeights.put(entry.getKey(), entry.getValue() / totalWeight);
        }

        // Calculate target counts per category
        Map<String, Integer> targetCountsPerCategory = new HashMap<>();
        for (Map.Entry<String, Double> entry : normalizedWeights.entrySet()) {
            String category = entry.getKey();
            double weight = entry.getValue();
            int targetCount = (int) Math.round(count * weight);
            targetCountsPerCategory.put(category, targetCount);
        }

        // Select items from each category (items are already ranked by ML model)
        List<FeedItem> selectedItems = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : targetCountsPerCategory.entrySet()) {
            String category = entry.getKey();
            int targetCount = entry.getValue();

            List<FeedItem> categoryItems = itemsByCategory.getOrDefault(category, Collections.emptyList());
            if (categoryItems.isEmpty()) continue;

            // Calculate reel and post counts for this category
            int targetReels = (int) Math.round(targetCount * REEL_RATIO);
            int targetPosts = targetCount - targetReels;

            // Separate reels and posts (they are already sorted by score from ML ranking)
            List<FeedItem> reels = categoryItems.stream()
                    .filter(FeedItem::isReel)
                    .collect(Collectors.toList());
            List<FeedItem> posts = categoryItems.stream()
                    .filter(FeedItem::isPost)
                    .collect(Collectors.toList());

            // Select top-ranked reels (already sorted by score)
            selectedItems.addAll(reels.stream().limit(targetReels).collect(Collectors.toList()));

            // Select top-ranked posts (already sorted by score)
            selectedItems.addAll(posts.stream().limit(targetPosts).collect(Collectors.toList()));
        }

        // Sort all selected items by score (descending) for final ordering
        selectedItems.sort(Comparator.comparingDouble(FeedItem::getScore).reversed());

        // Trim to requested count
        if (selectedItems.size() > count) {
            selectedItems = selectedItems.subList(0, count);
        }

        log.info("Selected {} items with ratio: {} reels, {} posts (all ML-ranked)",
                selectedItems.size(),
                selectedItems.stream().filter(FeedItem::isReel).count(),
                selectedItems.stream().filter(FeedItem::isPost).count());

        return selectedItems;
    }
}

