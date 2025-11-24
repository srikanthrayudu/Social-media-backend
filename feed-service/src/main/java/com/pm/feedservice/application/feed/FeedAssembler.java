package com.pm.feedservice.application.feed;

import com.pm.feedservice.domain.category.ContentCategory;
import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.domain.feed.BoxParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Assembles feed items by fetching from media service and organizing by category.
 */
@Component
public class FeedAssembler {
    private static final Logger log = LoggerFactory.getLogger(FeedAssembler.class);

    /**
     * All 15 categories for feed content.
     * Using centralized ContentCategory enum for consistency across services.
     */
    public static final List<String> CATEGORIES = ContentCategory.getAllCategoryNames();

    /**
     * Organize reels by their category for weighted merging.
     */
    public Map<String, List<Reel>> organizeByCategory(List<Reel> reels) {
        return reels.stream()
                .collect(Collectors.groupingBy(Reel::getCategory));
    }

    /**
     * Split reels into category boxes with default box parameters.
     */
    public List<CategoryBox> splitIntoBoxes(List<Reel> reels) {
        Map<String, List<Reel>> byCategory = organizeByCategory(reels);
        List<CategoryBox> boxes = new ArrayList<>();

        for (Map.Entry<String, List<Reel>> entry : byCategory.entrySet()) {
            String category = entry.getKey();
            List<Reel> categoryReels = entry.getValue();

            // Default box params - can be customized per category later
            BoxParams params = new BoxParams(1.0, 2.0, 3.0, 1.5);

            boxes.add(new CategoryBox(category, categoryReels, params));
        }

        return boxes;
    }

    /**
     * Simple placeholder for feed assembly logic.
     * In a full implementation, this would fetch from multiple sources.
     */
    public List<Reel> assembleFeed(String userId, int count) {
        log.debug("Assembling feed for user {} with count {}", userId, count);
        // This is a placeholder - actual implementation would fetch and organize content
        return List.of();
    }

    /**
     * Container for a category's reels and their ranking parameters.
     */
    public static class CategoryBox {
        private final String category;
        private final List<Reel> reels;
        private final BoxParams boxParams;

        public CategoryBox(String category, List<Reel> reels, BoxParams boxParams) {
            this.category = category;
            this.reels = reels;
            this.boxParams = boxParams;
        }

        public String getCategory() {
            return category;
        }

        public List<Reel> getReels() {
            return reels;
        }

        public BoxParams getBoxParams() {
            return boxParams;
        }
    }
}

