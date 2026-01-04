package com.pm.authservice.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Login request DTO.
 *
 * The 'identifier' field accepts either username or email.
 * The controller/service layer handles the distinction.
 *
 * Note: We avoid Jackson annotations for AOT/native-image compatibility.
 * If clients need to send 'username' or 'email' as field names,
 * provide separate DTOs or handle in a request adapter layer.
 */
public record LoginRequest(
        @NotBlank(message = "Identifier (username or email) is required")
        String identifier,

        @NotBlank(message = "Password is required")
        String password
) {}
