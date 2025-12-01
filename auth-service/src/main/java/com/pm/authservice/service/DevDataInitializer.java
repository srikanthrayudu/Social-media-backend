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
        log.info("═══════════════════════════════════════════════════════════");
        log.info("DevDataInitializer - Starting demo user creation check");
        log.info("═══════════════════════════════════════════════════════════");

        // Log configuration status
        log.info("Dev mode enabled: {}", devAuthConfig.isEnabled());
        log.info("Configured username: {}", devAuthConfig.getUsername());
        log.info("Configured email: {}", devAuthConfig.getEmail());

        if (!devAuthConfig.isEnabled()) {
            log.warn("⚠️  Dev mode is DISABLED. No demo user will be created.");
            log.warn("   Set AUTH_DEV_ENABLED=true to enable demo user creation");
            return;
        }

        String username = devAuthConfig.getUsername();
        String email = devAuthConfig.getEmail();
        String password = devAuthConfig.getPassword();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            log.error("❌ Dev mode enabled but username or password is not configured!");
            log.error("   Required: AUTH_DEV_USERNAME and AUTH_DEV_PASSWORD");
            log.error("   Current username: {}", username);
            log.error("   No demo user will be created.");
            return;
        }

        // Check if demo user already exists
        try {
            if (userRepository.findByUsername(username).isPresent()) {
                log.info("✓ Demo user '{}' already exists. Skipping creation.", username);
                log.info("  You can login with: username={}, password={}", username, password);
                return;
            }
        } catch (Exception e) {
            log.error("❌ Error checking if demo user exists: {}", e.getMessage(), e);
            log.error("   Will attempt to create anyway...");
        }

        // Create demo user
        try {
            log.info("Creating demo user: username={}, email={}", username, email);
            AppUser demoUser = authService.register(username, password, email);

            log.info("═══════════════════════════════════════════════════════════");
            log.info("✓ Demo user created successfully:");
            log.info("  Username: {}", demoUser.getUsername());
            log.info("  Email: {}", demoUser.getEmail() != null ? demoUser.getEmail() : "(none)");
            log.info("  Password: {}", password);
            log.info("  User ID: {}", demoUser.getId());
            log.info("  ");
            log.info("  Use these credentials to authenticate:");
            log.info("  POST /v1/auth/login");
            log.info("  {\"identifier\":\"{}\",\"password\":\"{}\"}", username, password);
            log.info("═══════════════════════════════════════════════════════════");
        } catch (Exception e) {
            log.error("═══════════════════════════════════════════════════════════");
            log.error("❌ Failed to create demo user!");
            log.error("   Username: {}", username);
            log.error("   Email: {}", email);
            log.error("   Error: {}", e.getMessage());
            log.error("   Stack trace:", e);
            log.error("═══════════════════════════════════════════════════════════");
            log.error("⚠️  You will need to create the user manually via register endpoint");
        }
    }
}
