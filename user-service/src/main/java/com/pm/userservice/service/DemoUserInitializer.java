package com.pm.userservice.service;

import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.webhook.UserSyncWebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Ensures demo user exists in user-service on startup.
 * This provides a fallback in case webhook sync fails.
 */

@Component
@Order(100) // Run after other initialization
public class DemoUserInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoUserInitializer.class);

    private final JdbcTemplate jdbcTemplate;
    private final UserSyncWebhookService userSyncWebhookService;

    public DemoUserInitializer(JdbcTemplate jdbcTemplate, UserSyncWebhookService userSyncWebhookService) {
        this.jdbcTemplate = jdbcTemplate;
        this.userSyncWebhookService = userSyncWebhookService;
    }

    @Override
    public void run(String... args) {
        try {
            log.info("════════════════════════════════════════════════════════");
            log.info("DemoUserInitializer - Ensuring demo user exists");
            log.info("════════════════════════════════════════════════════════");

            // Check if demo user exists
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ?",
                Integer.class,
                "demotest"
            );

            if (count != null && count > 0) {
                log.info("✓ Demo user already exists in user-service");
                log.info("  Username: demotest");
                log.info("  User ID: 1");
                return;
            }

            // Demo user doesn't exist - create it
            log.info("⚠️  Demo user not found - creating as fallback...");

            String sql = """
                INSERT INTO users (id, username, email, name, bio, created_at, updated_at)
                VALUES (1, 'demotest', 'demotest@example.com', 'Demo Test User',
                        'Demo user for testing and validation', NOW(), NOW())
                ON CONFLICT (id) DO UPDATE SET
                    username = EXCLUDED.username,
                    email = EXCLUDED.email,
                    name = EXCLUDED.name,
                    bio = EXCLUDED.bio,
                    updated_at = NOW()
                """;

            jdbcTemplate.update(sql);

            log.info("✓ Demo user created successfully in user-service");
            log.info("  Username: demotest");
            log.info("  Email: demotest@example.com");
            log.info("  User ID: 1");

            // Sync to messaging service
            try {
                User user = new User();
                user.setId(1L);
                user.setUsername("demotest");
                user.setEmail("demotest@example.com");
                user.setName("Demo Test User");
                user.setAvatarUrl(null); // Or default

                userSyncWebhookService.sendUserCreatedEvent(user);
                log.info("✓ Demo user sync event sent to messaging-service");
            } catch (Exception e) {
                log.warn("⚠️  Failed to sync demo user to messaging-service: {}", e.getMessage());
            }

            log.info("════════════════════════════════════════════════════════");

        } catch (Exception e) {
            log.warn("⚠️  Failed to initialize demo user: {}", e.getMessage());
            log.warn("   This is OK if webhook sync is working");
            log.debug("   Stack trace:", e);
        }
    }
}
