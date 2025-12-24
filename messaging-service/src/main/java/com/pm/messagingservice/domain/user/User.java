package com.pm.messagingservice.domain.user;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * User entity for messaging service
 * Stores ONLY minimal user information needed for message display
 *
 * Design: Store only essential display fields for performance
 * - userId: Reference to user-service
 * - username: Display name in messages (cached for performance)
 * - avatarUrl: Profile picture for chat UI (cached for performance)
 *
 * For full user details (email, bio, etc.), fetch from user-service
 */
@Document(collection = "users")
public class User {

    @Id
    private String id; // MongoDB ObjectId

    @Indexed(unique = true)
    private Long userId; // User ID from user-service (reference)

    @Indexed
    private String username; // Username for display in messages (cached)

    private String avatarUrl; // Avatar URL for chat display (cached)

    private Instant createdAt;

    private Instant updatedAt;

    // Private constructor for framework
    protected User() {
    }

    // Factory method for new user
    public static User create(Long userId, String username, String avatarUrl) {
        User user = new User();
        user.userId = userId;
        user.username = username;
        user.avatarUrl = avatarUrl;
        user.createdAt = Instant.now();
        user.updatedAt = Instant.now();
        return user;
    }

    // Getters
    public String getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    // Business methods
    public void updateProfile(String username, String avatarUrl) {
        if (username != null && !username.isBlank()) {
            this.username = username;
        }
        if (avatarUrl != null) {
            this.avatarUrl = avatarUrl;
        }
        this.updatedAt = Instant.now();
    }
}
