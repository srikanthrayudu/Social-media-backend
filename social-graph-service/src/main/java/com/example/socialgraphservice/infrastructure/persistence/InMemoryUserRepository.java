package com.example.socialgraphservice.infrastructure.persistence;

import com.example.socialgraphservice.domain.model.User;
import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.domain.repository.UserRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of UserRepository.
 *
 * IMPLEMENTATION STRATEGY:
 * - Uses ConcurrentHashMap for thread-safe operations
 * - Stores User aggregates keyed by UserId
 * - Simple CRUD operations
 *
 * FUTURE MIGRATION PATH:
 * When migrating to a distributed backend:
 *
 * 1. JanusGraph approach:
 *    - User aggregate stored as vertex properties
 *    - Relationships stored as edges
 *    - save() -> upsert vertex with properties
 *    - findById() -> g.V().has('userId', value)
 *
 * 2. Hybrid approach (PostgreSQL + Graph DB):
 *    - User data in PostgreSQL for ACID guarantees
 *    - Relationships in graph database for traversal performance
 *    - This repository would coordinate between both
 *
 * The interface remains the same, only implementation changes.
 */
public class InMemoryUserRepository implements UserRepository {

    private final Map<UserId, User> storage;

    public InMemoryUserRepository() {
        this.storage = new ConcurrentHashMap<>();
    }

    @Override
    public User save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        // Create a defensive copy by reconstituting
        User copy = User.reconstitute(
            user.getUserId(),
            new HashSet<>(user.getOutgoingRelationships())
        );

        storage.put(user.getUserId(), copy);

        return copy;
    }

    @Override
    public Optional<User> findById(UserId userId) {
        if (userId == null) {
            return Optional.empty();
        }

        User user = storage.get(userId);
        if (user == null) {
            return Optional.empty();
        }

        // Return a defensive copy
        User copy = User.reconstitute(
            user.getUserId(),
            new HashSet<>(user.getOutgoingRelationships())
        );

        return Optional.of(copy);
    }

    @Override
    public boolean exists(UserId userId) {
        return userId != null && storage.containsKey(userId);
    }

    @Override
    public void delete(UserId userId) {
        if (userId != null) {
            storage.remove(userId);
        }
    }

    @Override
    public Set<User> findAll() {
        return storage.values().stream()
            .map(user -> User.reconstitute(
                user.getUserId(),
                new HashSet<>(user.getOutgoingRelationships())
            ))
            .collect(Collectors.toSet());
    }

    @Override
    public Set<User> findByIds(Set<UserId> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptySet();
        }

        return userIds.stream()
            .map(this::findById)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toSet());
    }

    /**
     * Utility method for testing
     */
    public void clear() {
        storage.clear();
    }

    /**
     * Utility method to get storage size
     */
    public int size() {
        return storage.size();
    }
}

