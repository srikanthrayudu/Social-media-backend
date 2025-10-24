package com.pm.authservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DevAuthConfig {

    @Value("${auth.dev.enabled:false}")
    private boolean enabled;

    @Value("${auth.dev.username:demo}")
    private String username;

    // Optional email alias for identifier matching
    @Value("${auth.dev.email:}")
    private String email;

    @Value("${auth.dev.password:demo}")
    private String password;

    @Value("${auth.dev.user-id:0}")
    private long userId;

    // If provided, always return this token instead of generating a new one
    @Value("${auth.dev.static-token:}")
    private String staticToken;

    public boolean isEnabled() { return enabled; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public long getUserId() { return userId; }
    public String getStaticToken() { return staticToken; }
}

