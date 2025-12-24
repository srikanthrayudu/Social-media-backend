package com.pm.authservice.dto;

public record ErrorResponse(String error, String message) {
    public ErrorResponse(String error) {
        this(error, null);
    }
}
