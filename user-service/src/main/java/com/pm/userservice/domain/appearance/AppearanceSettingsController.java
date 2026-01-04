package com.pm.userservice.domain.appearance;

import com.pm.userservice.application.dto.SettingsDtos.*;
import com.pm.userservice.application.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Appearance Settings Controller
 *
 * Manages all appearance-related settings including:
 * - Theme (light/dark/system)
 * - Display preferences
 * - Font size
 * - Accent colors
 */
@RestController
@RequestMapping("/api/v1/users/appearance")
@Tag(name = "Appearance Settings", description = "User theme and appearance preferences")
public class AppearanceSettingsController {

    private final SettingsService settingsService;

    public AppearanceSettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get appearance settings", description = "Get theme and appearance settings")
    public ResponseEntity<AppearanceResponse> getAppearanceSettings(@PathVariable Long userId) {
        SettingsResponse settings = settingsService.getUserSettings(userId);
        ThemeSettings theme = settings.themeSettings();
        return ResponseEntity.ok(new AppearanceResponse(
                theme.theme(),
                "medium",  // default font size
                "default", // default accent color
                true       // default reduce motion
        ));
    }

    @PutMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update appearance settings", description = "Update theme and appearance preferences")
    public ResponseEntity<AppearanceResponse> updateAppearanceSettings(
            @PathVariable Long userId,
            @RequestBody AppearanceRequest request) {
        // Update theme through settings service
        if (request.theme() != null) {
            UpdateThemeSettingsRequest themeRequest = new UpdateThemeSettingsRequest(request.theme());
            settingsService.updateThemeSettings(userId, themeRequest);
        }

        // Return updated settings
        SettingsResponse settings = settingsService.getUserSettings(userId);
        return ResponseEntity.ok(new AppearanceResponse(
                settings.themeSettings().theme(),
                request.fontSize() != null ? request.fontSize() : "medium",
                request.accentColor() != null ? request.accentColor() : "default",
                request.reduceMotion() != null ? request.reduceMotion() : true
        ));
    }

    @PutMapping("/{userId}/theme")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update theme", description = "Set theme to light, dark, or system")
    public ResponseEntity<ThemeResponse> updateTheme(
            @PathVariable Long userId,
            @RequestBody ThemeRequest request) {
        UpdateThemeSettingsRequest themeRequest = new UpdateThemeSettingsRequest(request.theme());
        SettingsResponse settings = settingsService.updateThemeSettings(userId, themeRequest);
        return ResponseEntity.ok(new ThemeResponse(settings.themeSettings().theme()));
    }

    @GetMapping("/{userId}/theme")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get current theme", description = "Get the current theme setting")
    public ResponseEntity<ThemeResponse> getTheme(@PathVariable Long userId) {
        SettingsResponse settings = settingsService.getUserSettings(userId);
        return ResponseEntity.ok(new ThemeResponse(settings.themeSettings().theme()));
    }

    // ==================== DTOs ====================

    public record AppearanceResponse(
            String theme,
            String fontSize,
            String accentColor,
            Boolean reduceMotion) {}

    public record AppearanceRequest(
            String theme,
            String fontSize,
            String accentColor,
            Boolean reduceMotion) {}

    public record ThemeRequest(String theme) {}
    public record ThemeResponse(String theme) {}
}

