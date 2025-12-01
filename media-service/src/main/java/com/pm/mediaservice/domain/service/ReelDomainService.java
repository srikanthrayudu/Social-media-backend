package com.pm.mediaservice.domain.service;

import com.pm.mediaservice.domain.model.ReelAggregate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Domain Service for reel-related business logic
 * Contains operations that don't naturally fit within a single aggregate
 */
@Service
public class ReelDomainService {

    private static final Logger log = LoggerFactory.getLogger(ReelDomainService.class);

    /**
     * Calculate engagement score based on interactions
     * Uses percentage-based weighted formula:
     * - Like rate (likes/views) weighted 30%
     * - Share rate (shares/views) weighted 70%
     * - Normalized to 0-100 scale
     */
    public double calculateEngagementScore(ReelAggregate reel) {
        long views = reel.getViews();
        long likes = reel.getLikes();
        long shares = reel.getShares();

        // If no views yet, return 0
        if (views == 0) {
            log.debug("Reel {} has no views yet, score: 0.0", reel.getId());
            return 0.0;
        }

        // Calculate engagement rates
        double likeRate = (double) likes / views;
        double shareRate = (double) shares / views;

        // Weighted score (shares worth more than likes - 70% vs 30%)
        double score = (likeRate * 0.3) + (shareRate * 0.7);

        // Normalize to 0-100 scale
        double normalizedScore = Math.min(100.0, score * 100);

        log.debug("Calculated engagement score for reel {} (views={}, likes={}, shares={}): {}",
                  reel.getId(), views, likes, shares, normalizedScore);
        return normalizedScore;
    }

    /**
     * Validate reel content before publishing
     */
    public boolean isValidForPublishing(ReelAggregate reel) {
        if (reel.getMediaUrl() == null || reel.getMediaUrl().isBlank()) {
            log.warn("Reel {} missing media URL", reel.getId());
            return false;
        }

        if (reel.getDuration() <= 0) {
            log.warn("Reel {} has invalid duration", reel.getId());
            return false;
        }

        return true;
    }
}

