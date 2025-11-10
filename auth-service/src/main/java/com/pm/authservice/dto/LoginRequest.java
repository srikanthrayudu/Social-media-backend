package com.pm.authservice.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank @JsonAlias({"username", "email"}) String identifier,
        @NotBlank String password
) {}
