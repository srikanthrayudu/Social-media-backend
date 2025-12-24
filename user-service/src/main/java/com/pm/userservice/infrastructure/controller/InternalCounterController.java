package com.pm.userservice.infrastructure.controller;

import com.pm.userservice.application.service.UserCounterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Internal Counter Controller
 * Handles increment/decrement operations for user stats (posts, reels, etc.)
 * Called by other microservices (e.g., media-service) when content is created/deleted
 */
@RestController
@RequestMapping("/internal/users/{userId}")
@Tag(name = "Internal Counters", description = "Internal APIs for updating user statistics")
public class InternalCounterController {

    private static final Logger log = LoggerFactory.getLogger(InternalCounterController.class);

    private final UserCounterService counterService;

    public InternalCounterController(UserCounterService counterService) {
        this.counterService = counterService;
    }

    @PostMapping("/increment/posts")
    @Operation(summary = "Increment user's post count", description = "Called by media-service when a post is created")
    public ResponseEntity<Void> incrementPostCount(@PathVariable Long userId) {
        log.debug("📈 Incrementing post count for user {}", userId);
        counterService.incrementPostCount(userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/increment/reels")
    @Operation(summary = "Increment user's reel count", description = "Called by media-service when a reel is created")
    public ResponseEntity<Void> incrementReelCount(@PathVariable Long userId) {
        log.debug("📈 Incrementing reel count for user {}", userId);
        counterService.incrementReelCount(userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/decrement/posts")
    @Operation(summary = "Decrement user's post count", description = "Called by media-service when a post is deleted")
    public ResponseEntity<Void> decrementPostCount(@PathVariable Long userId) {
        log.debug("📉 Decrementing post count for user {}", userId);
        counterService.decrementPostCount(userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/decrement/reels")
    @Operation(summary = "Decrement user's reel count", description = "Called by media-service when a reel is deleted")
    public ResponseEntity<Void> decrementReelCount(@PathVariable Long userId) {
        log.debug("📉 Decrementing reel count for user {}", userId);
        counterService.decrementReelCount(userId);
        return ResponseEntity.ok().build();
    }
}

