package com.pm.authservice.dto;

public record UserSyncRequest(
        Long id,
        String username,
        String email,
        String name,
        boolean demoUser) {
}
