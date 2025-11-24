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
@RequestMapping("/internal")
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
                 req.username, req.id);

        try {
            UserDtos.UserResponse response = userService.create(req);
            log.info("✅ User sync completed successfully for: {} (ID: {})",
                     req.username, req.id);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("❌ Failed to sync user: {} (ID: {}). Error: {}",
                      req.username, req.id, e.getMessage());
            throw e;
        }
    }
}

