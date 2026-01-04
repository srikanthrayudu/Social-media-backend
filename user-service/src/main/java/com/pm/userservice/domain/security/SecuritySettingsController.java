package com.pm.userservice.domain.security;

import com.pm.userservice.application.dto.SettingsDtos.*;
import com.pm.userservice.application.service.SettingsService;
import com.pm.userservice.application.service.UserAuditService;
import com.pm.userservice.domain.audit.UserAuditLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Security Settings Controller
 *
 * Manages all security-related settings including:
 * - Two-factor authentication
 * - Login activity
 * - Security notifications
 * - Session management
 */
@RestController
@RequestMapping("/api/v1/users/security")
@Tag(name = "Security Settings", description = "User security and authentication management")
public class SecuritySettingsController {

    private final SettingsService settingsService;
    private final UserAuditService auditService;

    public SecuritySettingsController(SettingsService settingsService, UserAuditService auditService) {
        this.settingsService = settingsService;
        this.auditService = auditService;
    }

    // ==================== SECURITY SETTINGS ====================

    @GetMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get security settings", description = "Get all security settings for a user")
    public ResponseEntity<SecuritySettings> getSecuritySettings(@PathVariable Long userId) {
        SettingsResponse settings = settingsService.getUserSettings(userId);
        return ResponseEntity.ok(settings.securitySettings());
    }

    @PutMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update security settings", description = "Update security-related settings")
    public ResponseEntity<SecuritySettings> updateSecuritySettings(
            @PathVariable Long userId,
            @RequestBody UpdateSecuritySettingsRequest request) {
        SettingsResponse settings = settingsService.updateSecuritySettings(userId, request);
        return ResponseEntity.ok(settings.securitySettings());
    }

    // ==================== TWO-FACTOR AUTHENTICATION ====================

    @GetMapping("/{userId}/2fa")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get 2FA status", description = "Check if 2FA is enabled and method")
    public ResponseEntity<TwoFactorStatusResponse> getTwoFactorStatus(@PathVariable Long userId) {
        SettingsResponse settings = settingsService.getUserSettings(userId);
        SecuritySettings security = settings.securitySettings();
        return ResponseEntity.ok(new TwoFactorStatusResponse(
                security.twoFactorAuthEnabled(),
                security.twoFactorAuthMethod()
        ));
    }

    @PutMapping("/{userId}/2fa")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Configure 2FA", description = "Enable/disable and configure 2FA method")
    public ResponseEntity<TwoFactorStatusResponse> updateTwoFactor(
            @PathVariable Long userId,
            @RequestBody TwoFactorRequest request) {
        UpdateSecuritySettingsRequest updateRequest = new UpdateSecuritySettingsRequest(
                request.enabled(), request.method(), null, null);
        SettingsResponse settings = settingsService.updateSecuritySettings(userId, updateRequest);
        SecuritySettings security = settings.securitySettings();
        return ResponseEntity.ok(new TwoFactorStatusResponse(
                security.twoFactorAuthEnabled(),
                security.twoFactorAuthMethod()
        ));
    }

    // ==================== LOGIN ACTIVITY ====================

    @GetMapping("/{userId}/login-activity")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get login activity", description = "Get recent login history")
    public ResponseEntity<List<LoginActivityResponse>> getLoginActivity(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        List<UserAuditLog> logs = auditService.getLoginHistory(userId, limit);
        List<LoginActivityResponse> response = logs.stream()
                .map(log -> new LoginActivityResponse(
                        log.getId(),
                        log.getAction(),
                        log.getIpAddress(),
                        log.getUserAgent(),
                        log.getCreatedAt().toString()
                ))
                .toList();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{userId}/login-notifications")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Toggle login notifications", description = "Enable/disable login activity notifications")
    public ResponseEntity<SecuritySettings> updateLoginNotifications(
            @PathVariable Long userId,
            @RequestBody LoginNotificationRequest request) {
        UpdateSecuritySettingsRequest updateRequest = new UpdateSecuritySettingsRequest(
                null, null, request.enabled(), null);
        SettingsResponse settings = settingsService.updateSecuritySettings(userId, updateRequest);
        return ResponseEntity.ok(settings.securitySettings());
    }

    // ==================== SESSION MANAGEMENT ====================

    @GetMapping("/{userId}/sessions")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get active sessions", description = "Get list of active sessions")
    public ResponseEntity<List<SessionResponse>> getActiveSessions(@PathVariable Long userId) {
        // TODO: Implement session tracking when session management is added
        return ResponseEntity.ok(List.of());
    }

    @DeleteMapping("/{userId}/sessions/{sessionId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Terminate session", description = "End a specific session")
    public ResponseEntity<Void> terminateSession(
            @PathVariable Long userId,
            @PathVariable String sessionId) {
        // TODO: Implement session termination when session management is added
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/sessions")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Terminate all sessions", description = "End all sessions except current")
    public ResponseEntity<Void> terminateAllSessions(@PathVariable Long userId) {
        // TODO: Implement when session management is added
        return ResponseEntity.noContent().build();
    }

    // ==================== DTOs ====================

    public record TwoFactorStatusResponse(Boolean enabled, String method) {}
    public record TwoFactorRequest(Boolean enabled, String method) {}
    public record LoginNotificationRequest(Boolean enabled) {}

    public record LoginActivityResponse(
            Long id,
            String action,
            String ipAddress,
            String userAgent,
            String timestamp) {}

    public record SessionResponse(
            String sessionId,
            String deviceType,
            String browser,
            String location,
            String lastActive,
            boolean current) {}
}

