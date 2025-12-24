package com.pm.authservice.dto;

import java.util.Map;

public record WebAuthnAuthCompleteRequest(
        String username,
        String email,
        Map<String, Object> assertionResponse) {
}
