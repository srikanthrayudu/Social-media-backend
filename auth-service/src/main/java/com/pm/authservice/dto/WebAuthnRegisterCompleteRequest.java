package com.pm.authservice.dto;

import java.util.Map;

public record WebAuthnRegisterCompleteRequest(
        String username,
        String email,
        Map<String, Object> attestationResponse) {
}
