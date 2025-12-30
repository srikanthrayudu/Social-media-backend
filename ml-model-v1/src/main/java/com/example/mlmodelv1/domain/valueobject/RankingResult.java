package com.example.mlmodelv1.domain.valueobject;

import com.example.mlmodelv1.domain.entity.Reel;

import java.util.List;

/**
 * Sealed interface representing ranking operation results.
 * Enables exhaustive pattern matching with switch expressions.
 */
public sealed interface RankingResult {

    /**
     * Successful ranking with scored reels.
     */
    record Ranked(List<Reel> reels, long processingTimeMs) implements RankingResult {}

    /**
     * Empty result when no reels provided.
     */
    record Empty() implements RankingResult {}

    /**
     * Validation error result.
     */
    record ValidationError(String message) implements RankingResult {}

    /**
     * Model not ready error.
     */
    record ModelNotReady(String reason) implements RankingResult {}

    /**
     * Get reels if available using pattern matching.
     */
    default List<Reel> getReelsOrEmpty() {
        return switch (this) {
            case Ranked r -> r.reels();
            case Empty _, ValidationError _, ModelNotReady _ -> List.of();
        };
    }

    /**
     * Check if ranking was successful.
     */
    default boolean isSuccessful() {
        return this instanceof Ranked;
    }
}

