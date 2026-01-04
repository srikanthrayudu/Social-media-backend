package com.pm.mediaservice.application.controller;

import com.pm.mediaservice.application.dto.ReelResponse;
import com.pm.mediaservice.application.service.ReelApplicationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Internal API Controller for service-to-service communication.
 * These endpoints bypass JWT authentication and are meant for internal microservices like Feed Service.
 */
@RestController
@RequestMapping("/api/v1/internal/reels")
public class InternalReelsController {
    private static final Logger log = LoggerFactory.getLogger(InternalReelsController.class);

    private final ReelApplicationService applicationService;

    public InternalReelsController(ReelApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /**
     * Fetch reels by category for Feed Service.
     * No authentication required - internal service-to-service call.
     *
     * @param category Category to filter by
     * @param page Page number (0-based)
     * @param size Number of reels per page
     * @return List of reels
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ReelResponse>> getReelsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {

        log.info("Internal API: Fetching reels for category={}, page={}, size={}", category, page, size);

        List<ReelResponse> reels = applicationService.listReelsByCategory(category, page, size);

        log.info("Internal API: Returning {} reels for category {}", reels.size(), category);
        return ResponseEntity.ok(reels);
    }

    /**
     * Fetch all reels with pagination.
     * No authentication required - internal service-to-service call.
     *
     * @param page Page number (0-based)
     * @param size Number of reels per page
     * @return List of reels
     */
    @GetMapping
    public ResponseEntity<List<ReelResponse>> getAllReels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {

        log.info("Internal API: Fetching all reels, page={}, size={}", page, size);

        List<ReelResponse> reels = applicationService.listReels(page, size);

        log.info("Internal API: Returning {} reels", reels.size());
        return ResponseEntity.ok(reels);
    }

    /**
     * Get a specific reel by ID.
     * No authentication required - internal service-to-service call.
     *
     * @param id Reel ID
     * @return Reel details
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReelResponse> getReelById(@PathVariable Long id) {
        log.info("Internal API: Fetching reel with id={}", id);

        ReelResponse reel = applicationService.getReelById(id);
        if (reel == null) {
            log.warn("Internal API: Reel not found with id={}", id);
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(reel);
    }
}

