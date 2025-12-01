package com.pm.messagingservice.domain.user;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * User entity for messaging service
 * Stores minimal user information needed for messaging
 */
@Document(collection = "users")
public class User {

    @Id
    private String id; // MongoDB ObjectId

    @Indexed(unique = true)
    private Long userId; // User ID from auth-service

    @Indexed
    private String username;

    private String name;

    private String email;

    private boolean active; // true if user can send/receive messages

    private Instant createdAt;

    private Instant updatedAt;

    // Private constructor for framework
    protected User() {
    }

    // Factory method for new user
    public static User create(Long userId, String username, String email, String name) {
        User user = new User();
        user.userId = userId;
        user.username = username;
        user.email = email;
        user.name = name;
        user.active = true;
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

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    // Business methods
    public void disable() {
        this.active = false;
        this.updatedAt = Instant.now();
    }

    public void enable() {
        this.active = true;
        this.updatedAt = Instant.now();
    }

    public void updateProfile(String name, String email) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
        if (email != null && !email.isBlank()) {
            this.email = email;
        }
        this.updatedAt = Instant.now();
    }

    public void updateInfo(String username, String name, String email) {
        if (username != null && !username.isBlank()) {
            this.username = username;
        }
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
        if (email != null && !email.isBlank()) {
            this.email = email;
        }
        this.updatedAt = Instant.now();
    }
}
