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

    public double calculateEngagementScore(ReelAggregate reel) {
        long views = reel.getViews();
        long likes = reel.getLikes();
        long shares = reel.getShares();

        // Formula: views * 1 + likes * 5 + shares * 10
        double score = (views * 1.0) + (likes * 5.0) + (shares * 10.0);

        log.debug("Calculated engagement score for reel {} (views={}, likes={}, shares={}): {}",
                reel.getId(), views, likes, shares, score);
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
