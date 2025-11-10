package com.pm.userservice.domain.profile;

import com.pm.userservice.application.service.ProfileService;
import com.pm.userservice.application.service.ProfileService.ProfileResponse;
import com.pm.userservice.application.service.ProfileService.ProfileUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/profiles")
@Tag(name = "Profiles", description = "User profile APIs")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user profile by ID")
    public ProfileResponse getProfile(@PathVariable Long userId) {
        return profileService.get(userId);
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Get user profile by username")
    public ProfileResponse getProfileByUsername(@PathVariable String username) {
        return profileService.getByUsername(username);
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update user profile")
    public ProfileResponse updateProfile(
            @PathVariable Long userId,
            @RequestBody ProfileUpdateRequest request) {
        return profileService.update(userId, request);
    }
}

