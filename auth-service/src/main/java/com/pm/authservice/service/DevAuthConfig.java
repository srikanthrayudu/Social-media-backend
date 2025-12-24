package com.pm.authservice.service;

import com.pm.authservice.config.AuthProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration for demo/development credentials.
 * This allows developers to use demo credentials for login.
 * There are NO bypass mechanisms - authentication must go through normal login
 * flow.
 */
@Component
public class DevAuthConfig {

    private final AuthProperties authProperties;

    public DevAuthConfig(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    public boolean isEnabled() {
        return authProperties.dev().enabled();
    }

    public String getUsername() {
        return authProperties.dev().username();
    }

    public String getEmail() {
        return authProperties.dev().email();
    }

    public String getPassword() {
        return authProperties.dev().password();
    }
}
