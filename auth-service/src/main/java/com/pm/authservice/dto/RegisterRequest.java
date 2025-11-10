package com.pm.authservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        String username,
        @NotBlank String password,
        @NotBlank @Email(message = "must be a well-formed email address") String email
) {}
