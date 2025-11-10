package com.pm.userservice.domain.account;

import com.pm.userservice.application.service.AccountService;
import com.pm.userservice.application.service.AccountService.AccountCreateRequest;
import com.pm.userservice.application.service.AccountService.AccountResponse;
import com.pm.userservice.application.service.AccountService.AccountUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
@Tag(name = "Accounts", description = "User account management APIs")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @Operation(summary = "Create a new user account")
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(request));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user account by ID")
    public AccountResponse getAccount(@PathVariable Long userId) {
        return accountService.get(userId);
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get user account by email")
    public AccountResponse getAccountByEmail(@PathVariable String email) {
        return accountService.getByEmail(email);
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update user account")
    public AccountResponse updateAccount(
            @PathVariable Long userId,
            @RequestBody AccountUpdateRequest request) {
        return accountService.update(userId, request);
    }
}

