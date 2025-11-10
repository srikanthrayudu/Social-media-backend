package com.pm.feedservice.application.recommendation;

import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.application.feed.FeedService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for generating personalized recommendations.
 * Currently aliases to FeedService for MVP, but can be extended with different logic.
 */
@Service
public class RecommendationService {
    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);

    private final FeedService feedService;

    public RecommendationService(FeedService feedService) {
        this.feedService = feedService;
    }

    /**
     * Get recommendations for a user.
     * Alias to getFeed for MVP. In the future, could apply different logic.
     */
    public List<Reel> getRecommendations(String userId, int count) {
        return feedService.getFeed(userId, count);
    }
}

