package com.example.mlmodelv1.domain.valueobject;

/**
 * Value object for ranking weights.
 * Immutable record with compact constructor validation.
 */
public record RankingParameters(
        double viewsWeight,
        double likesWeight,
        double watchTimeWeight,
        double sharesWeight
) {
    /**
     * Compact constructor with validation.
     * Uses early return pattern for clarity.
     */
    public RankingParameters {
        validateWeight("Views", viewsWeight);
        validateWeight("Likes", likesWeight);
        validateWeight("Watch time", watchTimeWeight);
        validateWeight("Shares", sharesWeight);
    }

    private static void validateWeight(String name, double weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("%s weight cannot be negative".formatted(name));
        }
    }

    /**
     * Return weights as an ordered array for feature engineering.
     */
    public double[] getWeightsArray() {
        return new double[] {
            viewsWeight,
            likesWeight,
            watchTimeWeight,
            sharesWeight
        };
    }

    /**
     * Get total weight sum.
     */
    public double totalWeight() {
        return viewsWeight + likesWeight + watchTimeWeight + sharesWeight;
    }

    /**
     * Create normalized weights (sum to 1.0).
     */
    public RankingParameters normalized() {
        double total = totalWeight();
        if (total == 0) {
            return new RankingParameters(0.25, 0.25, 0.25, 0.25);
        }
        return new RankingParameters(
                viewsWeight / total,
                likesWeight / total,
                watchTimeWeight / total,
                sharesWeight / total
        );
    }
}
