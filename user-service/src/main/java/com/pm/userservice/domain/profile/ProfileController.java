package com.pm.userservice.domain.profile;

import com.pm.userservice.application.dto.PrivateProfileResponse;
import com.pm.userservice.application.dto.PublicProfileResponse;
import com.pm.userservice.application.service.ProfileService;
import com.pm.userservice.application.service.ProfileService.ProfileUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * Profile Controller - User-facing profile API with privacy controls
 *
 * Public endpoints show limited information (no email, phone, birthdate)
 * Private endpoints (/me) show full information for authenticated user
 */
@RestController
@RequestMapping("/api/v1/users/profile")
@Tag(name = "Profiles", description = "User profile APIs with privacy controls")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/{userId}")
    @Operation(
        summary = "Get public profile by ID",
        description = "Returns public profile information (excludes email, phone, birthdate)"
    )
    public PublicProfileResponse getPublicProfile(@PathVariable Long userId) {
        return profileService.getPublicProfile(userId);
    }

    @GetMapping("/username/{username}")
    @Operation(
        summary = "Get public profile by username",
        description = "Returns public profile information (excludes email, phone, birthdate)"
    )
    public PublicProfileResponse getPublicProfileByUsername(@PathVariable String username) {
        return profileService.getPublicProfileByUsername(username);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
        summary = "Get your own profile",
        description = "Returns full profile information including private data (email, phone, birthdate). Requires authentication."
    )
    public PrivateProfileResponse getMyProfile(
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        // TODO: Replace with @AuthenticationPrincipal when Spring Security is fully configured
        // For now, use X-User-Id header (set by API Gateway after JWT validation)
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required. Please authenticate.");
        }
        return profileService.getPrivateProfile(userId);
    }

    @PutMapping("/me")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
        summary = "Update your profile",
        description = "Update your profile information. Requires authentication."
    )
    public PrivateProfileResponse updateMyProfile(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestBody ProfileUpdateRequest request) {
        // TODO: Replace with @AuthenticationPrincipal when Spring Security is fully configured
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required. Please authenticate.");
        }
        return profileService.updateProfile(userId, request);
    }

    // ===== DEPRECATED ENDPOINTS (backward compatibility) =====

    /**
     * @deprecated Use getPublicProfile() instead. This endpoint exposes sensitive data.
     * Will be removed in future version.
     */
    @Deprecated
    @GetMapping("/{userId}/legacy")
    @Operation(
        summary = "Get profile (DEPRECATED)",
        description = "DEPRECATED: Use GET /profiles/{userId} instead. This endpoint will be removed.",
        deprecated = true
    )
    public ProfileService.ProfileResponse getProfileLegacy(@PathVariable Long userId) {
        return profileService.get(userId);
    }

    /**
     * @deprecated Use updateMyProfile() with /me endpoint instead
     * Will be removed in future version.
     */
    @Deprecated
    @PutMapping("/{userId}")
    @Operation(
        summary = "Update profile (DEPRECATED)",
        description = "DEPRECATED: Use PUT /profiles/me instead. This endpoint will be removed.",
        deprecated = true
    )
    public ProfileService.ProfileResponse updateProfileLegacy(
            @PathVariable Long userId,
            @RequestBody ProfileUpdateRequest request) {
        return profileService.update(userId, request);
    }
}



