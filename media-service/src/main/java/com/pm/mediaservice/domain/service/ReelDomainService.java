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
     */
    public double calculateEngagementScore(ReelAggregate reel) {
        // Simple scoring algorithm: weighted sum of interactions
        double viewWeight = 1.0;
        double likeWeight = 5.0;
        double shareWeight = 10.0;

        double score = (reel.getViews() * viewWeight) +
                      (reel.getLikes() * likeWeight) +
                      (reel.getShares() * shareWeight);

        log.debug("Calculated engagement score for reel {}: {}", reel.getId(), score);
        return score;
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

