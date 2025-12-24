package com.pm.authservice.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.pm.authservice.dto.UserSyncRequest;

@Component
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);

    private final UserServiceHttpClient httpClient;

    public UserServiceClient(UserServiceHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    /**
     * Creates a user in the User Service.
     * This is called during registration to ensure users exist in both services.
     *
     * @param authUserId The auth user ID (will be used as user ID in User Service)
     * @param username   The username
     * @param email      The email address
     * @param name       The display name (defaults to username if not provided)
     * @return true if user was created successfully, false otherwise
     */
    public boolean createUser(Long authUserId, String username, String email, String name) {
        try {
            String displayName = (name != null && !name.isBlank()) ? name : username;

            UserSyncRequest userRequest = new UserSyncRequest(
                    authUserId,
                    username,
                    email,
                    displayName,
                    false);

            log.debug("📤 Syncing user to User Service: {} ({}) with ID: {}", username, email, authUserId);

            httpClient.syncUser(userRequest);

            log.info("✅ Successfully synced user to User Service: {} ({}) with ID: {}",
                    username, email, authUserId);
            log.info("   → User profile, preferences, and settings initialized with defaults");
            return true;

        } catch (Exception e) {
            // Log but don't fail registration - user exists in Auth Service
            log.error("❌ Failed to sync user to User Service: {} ({}). Error: {}",
                    username, email, e.getMessage());
            log.error("   → Registration will continue, but user data may be incomplete.");
            log.error("   → Manual sync may be required for user ID: {}", authUserId);
            return false;
        }
    }

    /**
     * Checks if a user exists in the User Service.
     *
     * @param userId The user ID to check
     * @return true if user exists, false otherwise
     */
    public boolean userExists(Long userId) {
        try {
            httpClient.getUser(userId);
            return true;
        } catch (Exception e) {
            log.debug("User {} not found in User Service", userId);
            return false;
        }
    }
}
