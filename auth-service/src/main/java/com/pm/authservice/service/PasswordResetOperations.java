package com.pm.authservice.service;

public interface PasswordResetOperations {
    void requestReset(String email, String appBaseUrl);
    boolean resetPassword(String token, String newPassword);
}

