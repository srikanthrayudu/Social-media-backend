package com.pm.mlmodelv2.domain.valueobjects;

/**
 * Value Object: RankingParameters
 * Immutable object representing weights for ranking algorithm.
 */
public class RankingParameters {
    private final double viewsWeight;
    private final double likesWeight;
    private final double watchTimeWeight;
    private final double sharesWeight;

    /**
     * Validate value object constraints
     */
    public RankingParameters(double viewsWeight, double likesWeight, double watchTimeWeight, double sharesWeight) {
        if (viewsWeight < 0) {
            throw new IllegalArgumentException("Views weight cannot be negative");
        }
        if (likesWeight < 0) {
            throw new IllegalArgumentException("Likes weight cannot be negative");
        }
        if (watchTimeWeight < 0) {
            throw new IllegalArgumentException("Watch time weight cannot be negative");
        }
        if (sharesWeight < 0) {
            throw new IllegalArgumentException("Shares weight cannot be negative");
        }

        this.viewsWeight = viewsWeight;
        this.likesWeight = likesWeight;
        this.watchTimeWeight = watchTimeWeight;
        this.sharesWeight = sharesWeight;
    }

    /**
     * Return weights as an ordered array for feature engineering
     */
    public double[] getWeightsArray() {
        return new double[]{viewsWeight, likesWeight, watchTimeWeight, sharesWeight};
    }
}



    public double getViewsWeight() {
        return viewsWeight;
    }

    public double getLikesWeight() {
        return likesWeight;
    }

    public double getWatchTimeWeight() {
        return watchTimeWeight;
    }

    public double getSharesWeight() {
        return sharesWeight;
    }
