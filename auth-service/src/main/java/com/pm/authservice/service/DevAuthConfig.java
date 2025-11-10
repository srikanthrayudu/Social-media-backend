package com.pm.authservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Configuration for demo/development credentials.
 * This allows developers to use demo credentials for login.
 * There are NO bypass mechanisms - authentication must go through normal login flow.
 */
@Component
public class DevAuthConfig {

    @Value("${auth.dev.enabled:false}")
    private boolean enabled;

    @Value("${auth.dev.username:demo}")
    private String username;

    @Value("${auth.dev.email:}")
    private String email;

    @Value("${auth.dev.password:demo}")
    private String password;

    public boolean isEnabled() { return enabled; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
}

