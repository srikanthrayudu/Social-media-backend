package com.pm.contentviewertesting.dashboard;

import com.pm.contentviewertesting.dto.ReelDto;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for analyzing feed accuracy - comparing expected category distribution
 * (based on viewer preferences) with actual feed distribution.
 */
public class AccuracyAnalyzer {

    /**
     * Analyze how accurately the feed matches the viewer's preferences
     */
    public static AccuracyResult analyze(List<ReelDto> feed, ViewerPreferences preferences) {
        if (feed == null || feed.isEmpty()) {
            return new AccuracyResult(0, 0, 0, new LinkedHashMap<>(), new LinkedHashMap<>(),
                                      new ArrayList<>(), "No feed data to analyze");
        }

        int totalReels = feed.size();
        Map<String, Double> expectedWeights = preferences.getCategoryWeights();

        // Calculate actual distribution
        Map<String, Long> actualCounts = feed.stream()
            .collect(Collectors.groupingBy(
                r -> r.category() != null ? r.category() : "Unknown",
                Collectors.counting()
            ));

        Map<String, Double> actualPercentages = new LinkedHashMap<>();
        actualCounts.forEach((cat, count) ->
            actualPercentages.put(cat, (count * 100.0) / totalReels));

        // Calculate expected percentages
        Map<String, Double> expectedPercentages = new LinkedHashMap<>();
        expectedWeights.forEach((cat, weight) ->
            expectedPercentages.put(cat, weight * 100.0));

        // Calculate per-category accuracy
        List<CategoryAccuracy> categoryAccuracies = new ArrayList<>();
        double totalDeviation = 0;
        int categoriesAnalyzed = 0;

        for (Map.Entry<String, Double> entry : expectedWeights.entrySet()) {
            String category = entry.getKey();
            double expectedPct = entry.getValue() * 100.0;
            double actualPct = actualPercentages.getOrDefault(category, 0.0);

            double deviation = Math.abs(expectedPct - actualPct);
            double categoryAccuracy = Math.max(0, 100 - deviation * 2); // Penalize deviation

            int expectedCount = (int) Math.round(entry.getValue() * totalReels);
            int actualCount = actualCounts.getOrDefault(category, 0L).intValue();

            categoryAccuracies.add(new CategoryAccuracy(
                category, expectedPct, actualPct, expectedCount, actualCount,
                deviation, categoryAccuracy
            ));

            totalDeviation += deviation;
            categoriesAnalyzed++;
        }

        // Check for unexpected categories (categories in feed but not in preferences)
        for (String actualCat : actualPercentages.keySet()) {
            if (!expectedWeights.containsKey(actualCat)) {
                double actualPct = actualPercentages.get(actualCat);
                int actualCount = actualCounts.get(actualCat).intValue();
                categoryAccuracies.add(new CategoryAccuracy(
                    actualCat, 0.0, actualPct, 0, actualCount,
                    actualPct, 0.0 // Unexpected category = 0% accuracy for that category
                ));
                totalDeviation += actualPct;
                categoriesAnalyzed++;
            }
        }

        // Sort by expected percentage (highest first)
        categoryAccuracies.sort((a, b) -> Double.compare(b.expectedPercentage, a.expectedPercentage));

        // Calculate overall accuracy
        double avgDeviation = categoriesAnalyzed > 0 ? totalDeviation / categoriesAnalyzed : 0;
        double overallAccuracy = Math.max(0, 100 - avgDeviation);

        // Calculate weighted accuracy (more important categories count more)
        double weightedAccuracy = 0;
        double totalWeight = 0;
        for (CategoryAccuracy ca : categoryAccuracies) {
            double weight = expectedWeights.getOrDefault(ca.category, 0.0);
            if (weight > 0) {
                weightedAccuracy += ca.accuracy * weight;
                totalWeight += weight;
            }
        }
        if (totalWeight > 0) {
            weightedAccuracy = weightedAccuracy / totalWeight;
        }

        // Generate summary
        String summary = generateSummary(overallAccuracy, weightedAccuracy, categoryAccuracies);

        return new AccuracyResult(
            overallAccuracy, weightedAccuracy, avgDeviation,
            expectedPercentages, actualPercentages,
            categoryAccuracies, summary
        );
    }

    private static String generateSummary(double overall, double weighted, List<CategoryAccuracy> categories) {
        StringBuilder sb = new StringBuilder();

        if (weighted >= 90) {
            sb.append("🎯 Excellent! Feed matches preferences very well.");
        } else if (weighted >= 75) {
            sb.append("✅ Good! Feed mostly matches preferences.");
        } else if (weighted >= 60) {
            sb.append("⚠️ Fair. Some categories differ from preferences.");
        } else {
            sb.append("❌ Poor match. Feed differs significantly from preferences.");
        }

        // Find best and worst matches
        CategoryAccuracy best = categories.stream()
            .filter(c -> c.expectedPercentage > 0)
            .max(Comparator.comparingDouble(c -> c.accuracy))
            .orElse(null);

        CategoryAccuracy worst = categories.stream()
            .filter(c -> c.expectedPercentage > 0)
            .min(Comparator.comparingDouble(c -> c.accuracy))
            .orElse(null);

        if (best != null) {
            sb.append(" Best match: ").append(best.category)
              .append(" (").append(String.format("%.1f", best.accuracy)).append("%).");
        }

        if (worst != null && worst.accuracy < 70) {
            sb.append(" Needs improvement: ").append(worst.category)
              .append(" (").append(String.format("%.1f", worst.accuracy)).append("%).");
        }

        return sb.toString();
    }

    /**
     * Result of accuracy analysis
     */
    public static class AccuracyResult {
        public double overallAccuracy;
        public double weightedAccuracy;
        public double averageDeviation;
        public Map<String, Double> expectedPercentages;
        public Map<String, Double> actualPercentages;
        public List<CategoryAccuracy> categoryAccuracies;
        public String summary;

        public AccuracyResult(double overallAccuracy, double weightedAccuracy, double averageDeviation,
                             Map<String, Double> expectedPercentages, Map<String, Double> actualPercentages,
                             List<CategoryAccuracy> categoryAccuracies, String summary) {
            this.overallAccuracy = Math.round(overallAccuracy * 10) / 10.0;
            this.weightedAccuracy = Math.round(weightedAccuracy * 10) / 10.0;
            this.averageDeviation = Math.round(averageDeviation * 10) / 10.0;
            this.expectedPercentages = expectedPercentages;
            this.actualPercentages = actualPercentages;
            this.categoryAccuracies = categoryAccuracies;
            this.summary = summary;
        }
    }

    /**
     * Accuracy details for a single category
     */
    public static class CategoryAccuracy {
        public String category;
        public double expectedPercentage;
        public double actualPercentage;
        public int expectedCount;
        public int actualCount;
        public double deviation;
        public double accuracy;

        public CategoryAccuracy(String category, double expectedPercentage, double actualPercentage,
                               int expectedCount, int actualCount, double deviation, double accuracy) {
            this.category = category;
            this.expectedPercentage = Math.round(expectedPercentage * 10) / 10.0;
            this.actualPercentage = Math.round(actualPercentage * 10) / 10.0;
            this.expectedCount = expectedCount;
            this.actualCount = actualCount;
            this.deviation = Math.round(deviation * 10) / 10.0;
            this.accuracy = Math.round(accuracy * 10) / 10.0;
        }
    }
}

