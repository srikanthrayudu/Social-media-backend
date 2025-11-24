package com.pm.messagingservice.domain.user;

import java.util.Optional;

/**
 * Repository interface for User entity
 */
public interface UserRepository {

    /**
     * Save or update a user
     */
    User save(User user);

    /**
     * Find user by auth service user ID
     */
    Optional<User> findByUserId(Long userId);

    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);

    /**
     * Check if user exists by user ID
     */
    boolean existsByUserId(Long userId);

    /**
     * Delete user by user ID
     */
    void deleteByUserId(Long userId);
}

