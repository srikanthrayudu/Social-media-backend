package com.example.socialgraphservice.domain.repository;

import com.example.socialgraphservice.domain.model.User;
import com.example.socialgraphservice.domain.model.UserId;

import java.util.Optional;
import java.util.Set;

/**
 * Repository interface defining the contract for User persistence.
 *
 * DDD PRINCIPLES:
 * - This is a DOMAIN ABSTRACTION - part of the domain layer
 * - Expressed in terms of domain concepts (User, UserId)
 * - No infrastructure details (no SQL, no collection types)
 * - Implementation will be in infrastructure layer
 *
 * FUTURE-PROOFING:
 * This interface is designed to support multiple backends:
 * - Current: In-memory HashMap implementation
 * - Future: Distributed graph databases (JanusGraph, ArangoDB, etc.)
 *
 * The interface uses Set and simple queries to remain backend-agnostic.
 * More complex graph traversals are handled by Domain Services.
 */
public interface UserRepository {

    /**
     * Save or update a user aggregate
     *
     * @param user The user to persist
     * @return The persisted user
     */
    User save(User user);

    /**
     * Find a user by their ID
     *
     * @param userId The user ID to search for
     * @return Optional containing the user if found
     */
    Optional<User> findById(UserId userId);

    /**
     * Check if a user exists
     *
     * @param userId The user ID to check
     * @return true if user exists, false otherwise
     */
    boolean exists(UserId userId);

    /**
     * Delete a user
     *
     * @param userId The user ID to delete
     */
    void delete(UserId userId);

    /**
     * Get all users (mainly for testing and admin purposes)
     *
     * @return Set of all users
     */
    Set<User> findAll();

    /**
     * Find users by their IDs
     *
     * @param userIds Set of user IDs to find
     * @return Set of found users
     */
    Set<User> findByIds(Set<UserId> userIds);
}

