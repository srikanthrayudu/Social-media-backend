package com.pm.feedservice.infrastructure.external;

import com.pm.feedservice.domain.content.Reel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Client for Media Service to fetch reels, optionally filtered by category.
 */
@Component
public class MediaServiceClient {
    private static final Logger log = LoggerFactory.getLogger(MediaServiceClient.class);

    private final WebClient webClient;

    public MediaServiceClient(@Qualifier("mediaWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * Fetch latest reels for a category. Maps to internal Reel model with minimal fields.
     */
    public List<Reel> fetchByCategory(String category, int page, int size) {
        try {
            MediaReelDto[] resp = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/media/reels")
                            .queryParam("category", category)
                            .queryParam("page", Math.max(0, page))
                            .queryParam("size", Math.max(1, size))
                            .build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(MediaReelDto[].class)
                    .blockOptional().orElse(null);
            if (resp == null || resp.length == 0) return Collections.emptyList();
            List<Reel> out = new ArrayList<>(resp.length);
            for (MediaReelDto r : resp) {
                if (r == null || r.id == null) continue;
                String cat = (category != null && !category.isBlank())
                        ? category
                        : (r.categoryBoxes != null && !r.categoryBoxes.isEmpty() ? r.categoryBoxes.get(0) : "General");
                long duration = r.duration != null ? r.duration : 0L;
                out.add(Reel.builder()
                        .id(String.valueOf(r.id))
                        .title(Objects.requireNonNullElse(r.title, "Untitled"))
                        .views(0)
                        .likes(0)
                        .watchTime(duration)
                        .shares(0)
                        .category(cat)
                        .score(0.0)
                        .build());
            }
            return out;
        } catch (Exception e) {
            log.warn("Failed to fetch media for category {}: {}", category, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Fetch latest reels without category filter.
     */
    public List<Reel> fetchLatest(int size) {
        try {
            MediaReelDto[] resp = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/media/reels")
                            .queryParam("size", Math.max(1, size))
                            .build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(MediaReelDto[].class)
                    .blockOptional().orElse(null);
            if (resp == null || resp.length == 0) return Collections.emptyList();
            List<Reel> out = new ArrayList<>(resp.length);
            for (MediaReelDto r : resp) {
                if (r == null || r.id == null) continue;
                String cat = (r.categoryBoxes != null && !r.categoryBoxes.isEmpty()) ? r.categoryBoxes.get(0) : "General";
                long duration = r.duration != null ? r.duration : 0L;
                out.add(Reel.builder()
                        .id(String.valueOf(r.id))
                        .title(Objects.requireNonNullElse(r.title, "Untitled"))
                        .views(0)
                        .likes(0)
                        .watchTime(duration)
                        .shares(0)
                        .category(cat)
                        .score(0.0)
                        .build());
            }
            return out;
        } catch (Exception e) {
            log.warn("Failed to fetch latest media: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    // Internal DTO matching Media Service response shape
    private static class MediaReelDto {
        public Long id;
        public String title;
        public Long duration;
        public List<String> categoryBoxes;
    }
}

