package com.pm.userservice.infrastructure.controller;

import com.pm.userservice.application.service.UserAuditService;
import com.pm.userservice.domain.audit.UserAuditLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for user audit log management.
 * Provides endpoints for viewing user activity history.
 */
@RestController
@RequestMapping("/api/v1/users/{userId}/audit")
@Tag(name = "User Audit", description = "View user activity audit logs")
public class UserAuditController {

    private final UserAuditService auditService;

    public UserAuditController(UserAuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    @Operation(summary = "Get audit logs", description = "Get paginated audit logs for a user")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogs(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<UserAuditLog> logs = auditService.getAuditLogs(userId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        Page<AuditLogResponse> response = logs.map(this::toResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent audit logs", description = "Get recent audit logs for a user")
    public ResponseEntity<List<AuditLogResponse>> getRecentLogs(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        List<UserAuditLog> logs = auditService.getRecentLogs(userId, limit);
        List<AuditLogResponse> response = logs.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/login-history")
    @Operation(summary = "Get login history", description = "Get login history for a user")
    public ResponseEntity<List<AuditLogResponse>> getLoginHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        List<UserAuditLog> logs = auditService.getLoginHistory(userId, limit);
        List<AuditLogResponse> response = logs.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-date-range")
    @Operation(summary = "Get audit logs by date range", description = "Get audit logs within a date range")
    public ResponseEntity<List<AuditLogResponse>> getLogsByDateRange(
            @PathVariable Long userId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        Instant start = Instant.parse(startDate);
        Instant end = Instant.parse(endDate);
        List<UserAuditLog> logs = auditService.getLogsByDateRange(userId, start, end);
        List<AuditLogResponse> response = logs.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get action statistics", description = "Get count of actions by type")
    public ResponseEntity<List<ActionCountResponse>> getActionStats(@PathVariable Long userId) {
        List<Object[]> counts = auditService.getActionCounts(userId);
        List<ActionCountResponse> response = counts.stream()
                .map(arr -> new ActionCountResponse((String) arr[0], ((Number) arr[1]).longValue()))
                .toList();
        return ResponseEntity.ok(response);
    }

    private AuditLogResponse toResponse(UserAuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getUserId(),
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getOldValues(),
                log.getNewValues(),
                log.getIpAddress(),
                log.getUserAgent(),
                log.getCreatedAt().toString()
        );
    }

    // ==================== DTO RECORDS ====================

    public record AuditLogResponse(
            Long id,
            Long userId,
            String action,
            String entityType,
            Long entityId,
            Map<String, Object> oldValues,
            Map<String, Object> newValues,
            String ipAddress,
            String userAgent,
            String createdAt
    ) {}

    public record ActionCountResponse(String action, Long count) {}
}

