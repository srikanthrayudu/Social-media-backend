package com.pm.userservice.domain.user;

import com.pm.userservice.application.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * User Controller - Admin/Internal User Management API
 *
 * This controller is intended for:
 * - Administrative operations (list all, delete, etc.)
 * - Internal service-to-service communication
 * - User registration (create)
 *
 * For public profile viewing, use ProfileController instead (/profiles/*)
 *
 * TODO: Add @PreAuthorize security annotations for admin-only endpoints
 */
@RestController
@RequestMapping("/api/v1/user/admin")
@Tag(name = "User Management", description = "Admin/Internal user management APIs")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
        summary = "Get all users",
        description = "Admin only: List all users in the system. TODO: Add role check"
    )
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
        summary = "Get user by ID",
        description = "Admin/Internal only: Get full user details. For public profiles, use /profiles/{id}"
    )
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/email/{email}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
        summary = "Get user by email",
        description = "Internal only: Used by auth service for login"
    )
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    @GetMapping("/username/{username}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
        summary = "Get user by username",
        description = "Internal only: Used by auth service. For public profiles, use /profiles/username/{username}"
    )
    public ResponseEntity<User> getUserByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userService.getUserByUsername(username));
    }

    @PostMapping
    @Operation(
        summary = "Create a new user",
        description = "Public: User registration endpoint"
    )
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
        User created = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
        summary = "Update user",
        description = "Admin only: Full user update. For profile updates, use PUT /profiles/me"
    )
    public ResponseEntity<User> updateUser(@PathVariable Long id, @Valid @RequestBody User user) {
        return ResponseEntity.ok(userService.updateUser(id, user));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
        summary = "Delete user",
        description = "Admin only: Delete user account"
    )
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}

