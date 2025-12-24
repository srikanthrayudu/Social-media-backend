package com.pm.feedservice.infrastructure.external;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

/**
 * Declarative HTTP client for media-service using Spring's @HttpExchange.
 * This is the modern replacement for imperative WebClient calls.
 */
@HttpExchange("/internal")
public interface MediaServiceHttpClient {

    /**
     * Fetch reels by category.
     */
    @GetExchange("/reels/category/{category}")
    MediaReelDto[] fetchByCategory(
            @PathVariable("category") String category,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    /**
     * Fetch a specific reel by ID.
     */
    @GetExchange("/reels/{id}")
    MediaReelDto fetchById(@PathVariable("id") String id);

    /**
     * Fetch latest reels without category filter.
     */
    @GetExchange("/reels")
    MediaReelDto[] fetchLatest(@RequestParam("size") int size);

    /**
     * DTO representing a reel from media-service.
     */
    record MediaReelDto(
            Long id,
            String title,
            String description,
            String creatorId,
            Long duration,
            List<String> categoryBoxes,
            List<String> hashtags,
            List<String> tags,
            String mediaUrl,
            String thumbnailUrl,
            Long views,
            Long likes,
            Long shares,
            Double score,
            String status
    ) {}
}

