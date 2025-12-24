package com.pm.feedservice.application.feed;

import com.pm.feedservice.application.dto.CategoryBatchRequest;
import com.pm.feedservice.application.dto.CategoryBatchResponse;
import com.pm.feedservice.application.dto.PostBatchRequest;
import com.pm.feedservice.application.dto.PostBatchResponse;
import com.pm.feedservice.application.dto.UserMetadataDto;
import com.pm.feedservice.domain.content.Post;
import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.domain.feed.BoxParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service responsible for processing reels and posts in batches by category.
 * Handles the batch creation, ML model calls, and merging of results.
 */
@Service
public class BatchProcessingService {
    private static final Logger log = LoggerFactory.getLogger(BatchProcessingService.class);

    // Default batch size for sending reels to ML model
    private static final int DEFAULT_BATCH_SIZE = 50;

    private final BatchMLModelClient batchMLModelClient;

    public BatchProcessingService(BatchMLModelClient batchMLModelClient) {
        this.batchMLModelClient = batchMLModelClient;
    }

    /**
     * Process reels in category-wise batches and get ranked results.
     *
     * @param reelsByCategory Map of category to list of reels
     * @param userMetadata User metadata including category weights
     * @param targetFeedSize Target number of reels in final feed
     * @return Map of category to ranked reels
     */
    public Map<String, List<Reel>> processInBatches(
            Map<String, List<Reel>> reelsByCategory,
            UserMetadataDto userMetadata,
            int targetFeedSize) {

        Map<String, List<Reel>> rankedByCategory = new LinkedHashMap<>();

        // Process each category sequentially (one by one as per requirement)
        for (Map.Entry<String, List<Reel>> entry : reelsByCategory.entrySet()) {
            String category = entry.getKey();
            List<Reel> categoryReels = entry.getValue();

            if (categoryReels.isEmpty()) {
                log.debug("Skipping empty category: {}", category);
                continue;
            }

            // Get category-specific box params (can be customized per category)
            BoxParams boxParams = getBoxParamsForCategory(category, userMetadata);

            // Process this category in batches
            List<Reel> rankedReels = processCategoryInBatches(category, categoryReels, boxParams);

            rankedByCategory.put(category, rankedReels);
            log.debug("Processed category {} with {} reels, got {} ranked",
                     category, categoryReels.size(), rankedReels.size());
        }

        return rankedByCategory;
    }

    /**
     * Process a single category's reels in batches.
     */
    private List<Reel> processCategoryInBatches(String category, List<Reel> reels, BoxParams boxParams) {
        List<Reel> allRankedReels = new ArrayList<>();

        // Split into batches
        List<List<Reel>> batches = splitIntoBatches(reels, DEFAULT_BATCH_SIZE);
        int totalBatches = batches.size();

        log.debug("Processing category {} in {} batches", category, totalBatches);

        // Process each batch sequentially
        for (int i = 0; i < batches.size(); i++) {
            List<Reel> batch = batches.get(i);

            // Create batch request
            CategoryBatchRequest request = CategoryBatchRequest.fromReels(
                category, batch, boxParams, i + 1, totalBatches
            );

            // Send to ML model
            CategoryBatchResponse response = batchMLModelClient.rankBatch(request);

            if (response != null && response.getRankedReels() != null) {
                allRankedReels.addAll(response.toReels());
            } else {
                // Fallback: add original batch with default scores
                log.warn("ML model returned null for batch {}/{} in category {}",
                        i + 1, totalBatches, category);
                allRankedReels.addAll(batch);
            }
        }

        // Sort all ranked reels by score (descending)
        allRankedReels.sort(Comparator.comparingDouble(Reel::getScore).reversed());

        return allRankedReels;
    }

    /**
     * Split a list into batches of specified size.
     */
    private <T> List<List<T>> splitIntoBatches(List<T> list, int batchSize) {
        List<List<T>> batches = new ArrayList<>();
        for (int i = 0; i < list.size(); i += batchSize) {
            batches.add(list.subList(i, Math.min(i + batchSize, list.size())));
        }
        return batches;
    }

    /**
     * Get box parameters customized for a specific category.
     * Different categories may have different weight preferences.
     */
    private BoxParams getBoxParamsForCategory(String category, UserMetadataDto userMetadata) {
        // Default params
        double wViews = 1.0;
        double wLikes = 2.0;
        double wWatchTime = 3.0;
        double wShares = 1.5;

        // Customize based on category (example customizations)
        switch (category.toLowerCase()) {
            case "music":
            case "gaming":
                // These categories favor watch time more
                wWatchTime = 4.0;
                wLikes = 2.5;
                break;
            case "news":
            case "politics":
                // These categories favor shares and views
                wShares = 2.5;
                wViews = 2.0;
                wWatchTime = 2.0;
                break;
            case "education":
            case "science":
                // Educational content favors watch time completion
                wWatchTime = 4.5;
                wLikes = 1.5;
                break;
            case "sports":
            case "health":
                // Engagement-focused
                wLikes = 3.0;
                wShares = 2.0;
                break;
        }

        return new BoxParams(wViews, wLikes, wWatchTime, wShares);
    }

    /**
     * Select reels from ranked categories based on user category weights.
     * The final feed will have reels INTERLEAVED from different categories,
     * not grouped by category.
     *
     * @param rankedByCategory Map of category to ranked reels
     * @param userMetadata User metadata with category weights
     * @param targetCount Target number of reels for final feed
     * @return List of reels selected and mixed from all categories
     */
    public List<Reel> selectByWeights(
            Map<String, List<Reel>> rankedByCategory,
            UserMetadataDto userMetadata,
            int targetCount) {

        if (rankedByCategory.isEmpty() || targetCount <= 0) {
            return List.of();
        }

        Map<String, Double> weights = userMetadata.getCategoryWeights();
        if (weights == null || weights.isEmpty()) {
            // Equal distribution if no weights
            weights = createEqualWeights(rankedByCategory.keySet());
        }

        // Normalize weights for present categories only
        Map<String, Double> normalizedWeights = normalizeWeights(weights, rankedByCategory.keySet());

        // Calculate allocation per category
        Map<String, Integer> allocation = calculateAllocation(normalizedWeights, targetCount);

        // Collect reels from each category based on allocation
        Map<String, List<Reel>> selectedByCategory = new LinkedHashMap<>();

        for (Map.Entry<String, Integer> entry : allocation.entrySet()) {
            String category = entry.getKey();
            int count = entry.getValue();
            List<Reel> categoryReels = rankedByCategory.get(category);

            if (categoryReels != null && !categoryReels.isEmpty()) {
                // Take top 'count' reels from this category (already sorted by score)
                int actualCount = Math.min(count, categoryReels.size());
                selectedByCategory.put(category, new ArrayList<>(categoryReels.subList(0, actualCount)));
                log.debug("Selected {} reels from category {} (requested: {})",
                         actualCount, category, count);
            }
        }

        // MIX/INTERLEAVE reels from all categories using weighted round-robin
        List<Reel> mixedFeed = interleaveCategoryReels(selectedByCategory, normalizedWeights);

        log.info("Built mixed feed with {} reels from {} categories", mixedFeed.size(), selectedByCategory.size());

        // If we don't have enough reels, fill from remaining
        if (mixedFeed.size() < targetCount) {
            fillRemaining(mixedFeed, rankedByCategory, targetCount);
        }

        return mixedFeed;
    }

    /**
     * Interleave reels from different categories using weighted round-robin.
     * Higher weight categories appear more frequently but still mixed with others.
     *
     * Algorithm:
     * 1. Sort categories by weight (highest first)
     * 2. Use weighted round-robin: categories with higher weights get picked more often
     * 3. Result: varied feed with natural mixing of all categories
     */
    private List<Reel> interleaveCategoryReels(Map<String, List<Reel>> selectedByCategory,
                                                Map<String, Double> weights) {
        if (selectedByCategory.isEmpty()) {
            return List.of();
        }

        // Calculate total reels to interleave
        int totalReels = selectedByCategory.values().stream()
            .mapToInt(List::size)
            .sum();

        List<Reel> interleaved = new ArrayList<>(totalReels);

        // Create iterators for each category
        Map<String, Iterator<Reel>> iterators = new LinkedHashMap<>();
        for (Map.Entry<String, List<Reel>> entry : selectedByCategory.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                iterators.put(entry.getKey(), entry.getValue().iterator());
            }
        }

        if (iterators.isEmpty()) {
            return List.of();
        }

        // Sort categories by weight (descending) for priority
        List<String> sortedCategories = weights.entrySet().stream()
            .filter(e -> iterators.containsKey(e.getKey()))
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());


        // Track how many we've taken from each category for fair distribution
        Map<String, Integer> taken = new HashMap<>();
        for (String cat : sortedCategories) {
            taken.put(cat, 0);
        }

        // Interleave using a pattern that respects weights but mixes content
        int position = 0;
        while (!iterators.isEmpty() && interleaved.size() < totalReels) {
            // Use position-based selection for variety
            // Every N positions, we cycle through all categories
            int cycleLength = Math.max(3, sortedCategories.size()); // At least 3 for good mixing
            int cyclePosition = position % cycleLength;

            String selectedCategory = null;

            if (cyclePosition < sortedCategories.size()) {
                // Direct category selection based on sorted order
                String candidate = sortedCategories.get(cyclePosition % sortedCategories.size());
                if (iterators.containsKey(candidate)) {
                    selectedCategory = candidate;
                }
            }

            // Fallback: find any category with remaining reels
            if (selectedCategory == null) {
                for (String cat : sortedCategories) {
                    if (iterators.containsKey(cat)) {
                        selectedCategory = cat;
                        break;
                    }
                }
            }

            if (selectedCategory != null && iterators.containsKey(selectedCategory)) {
                Iterator<Reel> it = iterators.get(selectedCategory);
                if (it.hasNext()) {
                    interleaved.add(it.next());
                    taken.merge(selectedCategory, 1, Integer::sum);
                }
                if (!it.hasNext()) {
                    iterators.remove(selectedCategory);
                    // Update sorted categories list
                    sortedCategories.remove(selectedCategory);
                }
            }

            position++;

            // Safety check to prevent infinite loop
            if (position > totalReels * 2) {
                log.warn("Breaking interleave loop - safety limit reached");
                break;
            }
        }

        log.debug("Interleaved {} reels from {} categories: {}",
                 interleaved.size(), taken.size(), taken);

        return interleaved;
    }

    private Map<String, Double> createEqualWeights(Set<String> categories) {
        double equalWeight = 1.0 / categories.size();
        return categories.stream()
            .collect(Collectors.toMap(c -> c, c -> equalWeight));
    }

    private Map<String, Double> normalizeWeights(Map<String, Double> weights, Set<String> presentCategories) {
        Map<String, Double> filtered = new HashMap<>();
        double sum = 0.0;

        for (String category : presentCategories) {
            double weight = weights.getOrDefault(category, 0.0);
            if (weight > 0) {
                filtered.put(category, weight);
                sum += weight;
            }
        }

        // Normalize to sum to 1.0
        if (sum > 0) {
            final double finalSum = sum;
            filtered.replaceAll((k, v) -> v / finalSum);
        }

        return filtered;
    }

    private Map<String, Integer> calculateAllocation(Map<String, Double> normalizedWeights, int targetCount) {
        Map<String, Integer> allocation = new LinkedHashMap<>();
        Map<String, Double> fractions = new LinkedHashMap<>();
        int allocated = 0;

        // Initial allocation using floor
        for (Map.Entry<String, Double> entry : normalizedWeights.entrySet()) {
            double ideal = entry.getValue() * targetCount;
            int floor = (int) Math.floor(ideal);
            allocation.put(entry.getKey(), floor);
            fractions.put(entry.getKey(), ideal - floor);
            allocated += floor;
        }

        // Distribute remaining by largest fractional parts
        int remaining = targetCount - allocated;
        List<Map.Entry<String, Double>> sortedFractions = fractions.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .collect(Collectors.toList());

        for (int i = 0; i < remaining && i < sortedFractions.size(); i++) {
            String category = sortedFractions.get(i).getKey();
            allocation.merge(category, 1, Integer::sum);
        }

        return allocation;
    }

    private void fillRemaining(List<Reel> selected, Map<String, List<Reel>> rankedByCategory, int targetCount) {
        Set<String> selectedIds = selected.stream()
            .map(Reel::getId)
            .collect(Collectors.toSet());

        // Round-robin through categories to fill remaining slots
        int[] indices = new int[rankedByCategory.size()];
        List<List<Reel>> categoryLists = new ArrayList<>(rankedByCategory.values());

        int categoryIndex = 0;
        while (selected.size() < targetCount && !categoryLists.isEmpty()) {
            List<Reel> currentList = categoryLists.get(categoryIndex);

            while (indices[categoryIndex] < currentList.size()) {
                Reel reel = currentList.get(indices[categoryIndex]);
                indices[categoryIndex]++;

                if (!selectedIds.contains(reel.getId())) {
                    selected.add(reel);
                    selectedIds.add(reel.getId());
                    break;
                }
            }

            categoryIndex = (categoryIndex + 1) % categoryLists.size();
        }
    }

    /**
     * Process posts in category-wise batches and get ranked results.
     *
     * @param postsByCategory Map of category to list of posts
     * @param userMetadata User metadata including category weights
     * @param targetFeedSize Target number of posts in final feed
     * @return Map of category to ranked posts
     */
    public Map<String, List<Post>> processPostsInBatches(
            Map<String, List<Post>> postsByCategory,
            UserMetadataDto userMetadata,
            int targetFeedSize) {

        Map<String, List<Post>> rankedByCategory = new LinkedHashMap<>();

        // Process each category sequentially
        for (Map.Entry<String, List<Post>> entry : postsByCategory.entrySet()) {
            String category = entry.getKey();
            List<Post> categoryPosts = entry.getValue();

            if (categoryPosts.isEmpty()) {
                log.debug("Skipping empty category: {}", category);
                continue;
            }

            // Get category-specific box params
            BoxParams boxParams = getBoxParamsForCategory(category, userMetadata);

            // Process this category in batches
            List<Post> rankedPosts = processPostCategoryInBatches(category, categoryPosts, boxParams);

            rankedByCategory.put(category, rankedPosts);
            log.debug("Processed category {} with {} posts, got {} ranked",
                     category, categoryPosts.size(), rankedPosts.size());
        }

        return rankedByCategory;
    }

    /**
     * Process a single category's posts in batches.
     */
    private List<Post> processPostCategoryInBatches(String category, List<Post> posts, BoxParams boxParams) {
        List<Post> allRankedPosts = new ArrayList<>();

        // Split into batches
        List<List<Post>> batches = splitIntoBatches(posts, DEFAULT_BATCH_SIZE);
        int totalBatches = batches.size();

        log.debug("Processing category {} in {} batches", category, totalBatches);

        // Process each batch sequentially
        for (int i = 0; i < batches.size(); i++) {
            List<Post> batch = batches.get(i);

            // Create batch request
            PostBatchRequest request = PostBatchRequest.fromPosts(
                category, batch, boxParams, i + 1, totalBatches
            );

            // Send to ML model
            PostBatchResponse response = batchMLModelClient.rankPostBatch(request);

            if (response != null && response.getRankedPosts() != null) {
                allRankedPosts.addAll(response.toPosts());
            } else {
                // Fallback: add original batch with default scores
                log.warn("ML model returned null for post batch {}/{} in category {}",
                        i + 1, totalBatches, category);
                allRankedPosts.addAll(batch);
            }
        }

        // Sort all ranked posts by score (descending)
        allRankedPosts.sort(Comparator.comparingDouble(Post::getScore).reversed());

        return allRankedPosts;
    }
}

