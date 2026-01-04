package com.pm.userservice.domain.account;

import com.pm.userservice.application.dto.SettingsDtos.*;
import com.pm.userservice.application.service.AccountService;
import com.pm.userservice.application.service.AccountService.AccountCreateRequest;
import com.pm.userservice.application.service.AccountService.AccountResponse;
import com.pm.userservice.application.service.AccountService.AccountUpdateRequest;
import com.pm.userservice.application.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Account Controller
 *
 * Manages user account operations including:
 * - Account creation and registration
 * - Account information retrieval
 * - Account updates
 * - Account deactivation
 */
@RestController
@RequestMapping("/api/v1/users/account")
@Tag(name = "Account", description = "User account management APIs")
public class AccountController {

    private final AccountService accountService;
    private final SettingsService settingsService;

    public AccountController(AccountService accountService, SettingsService settingsService) {
        this.accountService = accountService;
        this.settingsService = settingsService;
    }

    // ==================== ACCOUNT CRUD ====================

    @PostMapping
    @Operation(summary = "Create a new user account", description = "Register a new user account")
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(request));
    }

    @GetMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get user account", description = "Get user account information by ID")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long userId) {
        return ResponseEntity.ok(accountService.get(userId));
    }

    @GetMapping("/email/{email}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get account by email", description = "Get user account by email address")
    public ResponseEntity<AccountResponse> getAccountByEmail(@PathVariable String email) {
        return ResponseEntity.ok(accountService.getByEmail(email));
    }

    @PutMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update user account", description = "Update account information")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable Long userId,
            @RequestBody AccountUpdateRequest request) {
        return ResponseEntity.ok(accountService.update(userId, request));
    }

    // ==================== ACCOUNT SETTINGS ====================

    @GetMapping("/{userId}/settings")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get account settings", description = "Get account-specific settings")
    public ResponseEntity<AccountSettings> getAccountSettings(@PathVariable Long userId) {
        SettingsResponse settings = settingsService.getUserSettings(userId);
        return ResponseEntity.ok(settings.accountSettings());
    }

    @PutMapping("/{userId}/settings")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update account settings", description = "Update account-specific settings")
    public ResponseEntity<AccountSettings> updateAccountSettings(
            @PathVariable Long userId,
            @RequestBody UpdateAccountSettingsRequest request) {
        SettingsResponse settings = settingsService.updateAccountSettings(userId, request);
        return ResponseEntity.ok(settings.accountSettings());
    }

    // ==================== ACCOUNT ACTIONS ====================

    @PostMapping("/{userId}/deactivate")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Deactivate account", description = "Temporarily deactivate user account")
    public ResponseEntity<AccountStatusResponse> deactivateAccount(
            @PathVariable Long userId,
            @RequestBody(required = false) DeactivationRequest request) {
        // TODO: Implement account deactivation
        return ResponseEntity.ok(new AccountStatusResponse(userId, "DEACTIVATED", "Account temporarily deactivated"));
    }

    @PostMapping("/{userId}/reactivate")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Reactivate account", description = "Reactivate a deactivated account")
    public ResponseEntity<AccountStatusResponse> reactivateAccount(@PathVariable Long userId) {
        // TODO: Implement account reactivation
        return ResponseEntity.ok(new AccountStatusResponse(userId, "ACTIVE", "Account reactivated"));
    }

    @DeleteMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Delete account", description = "Permanently delete user account")
    public ResponseEntity<Void> deleteAccount(
            @PathVariable Long userId,
            @RequestBody(required = false) DeleteAccountRequest request) {
        // TODO: Implement account deletion with verification
        return ResponseEntity.noContent().build();
    }

    // ==================== DTOs ====================

    public record DeactivationRequest(String reason) {}
    public record DeleteAccountRequest(String password, String confirmationCode) {}
    public record AccountStatusResponse(Long userId, String status, String message) {}
}
