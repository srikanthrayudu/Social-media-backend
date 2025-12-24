package com.pm.authservice.dto;

public record LoginResponse(String token, Long userId) {
}
