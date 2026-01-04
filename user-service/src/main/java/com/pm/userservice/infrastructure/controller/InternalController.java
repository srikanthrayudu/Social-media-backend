package com.pm.userservice.infrastructure.controller;

import com.pm.userservice.application.dto.UserDtos;
import com.pm.userservice.application.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Internal API endpoints for service-to-service communication.
 * These endpoints are intended to be called by other microservices (e.g., auth-service)
 * and should be protected by internal network security or API keys.
 */
@RestController
@RequestMapping("/api/v1/internal")
@Tag(name = "Internal", description = "Internal APIs for service-to-service communication")
public class InternalController {

    private static final Logger log = LoggerFactory.getLogger(InternalController.class);

    private final UserService userService;

    public InternalController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Sync user from Auth Service.
     * This endpoint is called by the auth-service when a new user registers.
     * It creates the user in user-service with the same ID, username, and email,
     * and initializes all related tables with default values.
     *
     * @param req The user creation request
     * @return The created user response
     */
    @PostMapping("/sync-user")
    @Operation(summary = "Sync user from Auth Service (Internal API)")
    public ResponseEntity<UserDtos.UserResponse> syncUser(@Valid @RequestBody UserDtos.CreateUserRequest req) {
        log.info("📥 Received user sync request from Auth Service for user: {} (ID: {})",
                 req.username(), req.id());

        try {
            UserDtos.UserResponse response = UserService.toUserResponse(userService.create(req));
            log.info("✅ User sync completed successfully for: {} (ID: {})",
                     req.username(), req.id());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("❌ Failed to sync user: {} (ID: {}). Error: {}",
                      req.username(), req.id(), e.getMessage());
            throw e;
        }
    }

    /**
     * Check if a user exists by ID.
     * Used by other services (e.g., media-service) to validate creator IDs.
     *
     * @param userId The user ID to check
     * @return true if user exists and is active, false otherwise
     */
    @GetMapping("/users/{userId}/exists")
    @Operation(summary = "Check if user exists (Internal API)")
    public ResponseEntity<Boolean> userExists(@PathVariable Long userId) {
        log.debug("🔍 Checking if user exists: {}", userId);
        boolean exists = userService.exists(userId);
        log.debug("User {} exists: {}", userId, exists);
        return ResponseEntity.ok(exists);
    }

    /**
     * Get user's upload quota information.
     * Used by media-service to check if user can upload more content.
     *
     * @param userId The user ID
     * @return UserQuotaDTO with quota information
     */
    @GetMapping("/users/{userId}/quota")
    @Operation(summary = "Get user upload quota (Internal API)")
    public ResponseEntity<UserDtos.UserQuotaResponse> getUserQuota(@PathVariable Long userId) {
        log.debug("📊 Fetching quota for user: {}", userId);
        UserDtos.UserQuotaResponse quota = userService.getUserQuota(userId);
        return ResponseEntity.ok(quota);
    }

    /**
     * Get user profile by ID.
     * Used by other services to enrich data with user information.
     *
     * @param userId The user ID
     * @return UserResponse with user details
     */
    @GetMapping("/users/{userId}")
    @Operation(summary = "Get user by ID (Internal API)")
    public ResponseEntity<UserDtos.UserResponse> getUser(@PathVariable Long userId) {
        log.debug("👤 Fetching user profile: {}", userId);
        UserDtos.UserResponse user = userService.findById(userId)
                .map(UserService::toUserResponse)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(user);
    }
}


