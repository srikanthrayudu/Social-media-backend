package com.pm.authservice.service;

import com.pm.authservice.model.AppUser;
import com.pm.authservice.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Initializes demo user data when dev mode is enabled.
 * This creates a demo user that can be used for development/testing.
 * The user must still authenticate through the normal login flow.
 */
@Component
public class DevDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataInitializer.class);

    private final DevAuthConfig devAuthConfig;
    private final AuthService authService;
    private final AppUserRepository userRepository;

    public DevDataInitializer(DevAuthConfig devAuthConfig,
                              AuthService authService,
                              AppUserRepository userRepository) {
        this.devAuthConfig = devAuthConfig;
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (!devAuthConfig.isEnabled()) {
            log.info("Dev mode is disabled. No demo user will be created.");
            return;
        }

        String username = devAuthConfig.getUsername();
        String email = devAuthConfig.getEmail();
        String password = devAuthConfig.getPassword();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            log.warn("Dev mode enabled but username or password is not configured. No demo user will be created.");
            return;
        }

        // Check if demo user already exists
        if (userRepository.findByUsername(username).isPresent()) {
            log.info("Demo user '{}' already exists. Skipping creation.", username);
            return;
        }

        try {
            AppUser demoUser = authService.register(username, password, email);
            log.info("✓ Demo user created successfully:");
            log.info("  Username: {}", demoUser.getUsername());
            log.info("  Email: {}", demoUser.getEmail() != null ? demoUser.getEmail() : "(none)");
            log.info("  Password: {}", password);
            log.info("  Use POST /api/auth/login with these credentials to authenticate.");
        } catch (Exception e) {
            log.error("Failed to create demo user: {}", e.getMessage());
        }
    }
}

