package com.pm.userservice.application.service;

import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.infrastructure.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing user content counters (posts, reels, followers, etc.)
 * Called by other microservices when content is created/deleted
 */
@Service
public class UserCounterService {

    private static final Logger log = LoggerFactory.getLogger(UserCounterService.class);

    private final UserRepository userRepository;

    public UserCounterService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Increment user's post count
     * Called by media-service when a post is created
     */
    @Transactional
    @CacheEvict(value = "users", key = "#userId")
    public void incrementPostCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Long currentCount = user.getPostsCount() != null ? user.getPostsCount() : 0L;
        user.setPostsCount(currentCount + 1);
        userRepository.save(user);

        log.info("✅ Incremented post count for user {} from {} to {}", userId, currentCount, currentCount + 1);
    }

    /**
     * Increment user's reel count
     * Called by media-service when a reel is created
     */
    @Transactional
    @CacheEvict(value = "users", key = "#userId")
    public void incrementReelCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Long currentCount = user.getReelsCount() != null ? user.getReelsCount() : 0L;
        user.setReelsCount(currentCount + 1);
        userRepository.save(user);

        log.info("✅ Incremented reel count for user {} from {} to {}", userId, currentCount, currentCount + 1);
    }

    /**
     * Decrement user's post count
     * Called by media-service when a post is deleted
     */
    @Transactional
    @CacheEvict(value = "users", key = "#userId")
    public void decrementPostCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Long currentCount = user.getPostsCount() != null ? user.getPostsCount() : 0L;
        // Prevent negative counts
        if (currentCount > 0) {
            user.setPostsCount(currentCount - 1);
            userRepository.save(user);
            log.info("✅ Decremented post count for user {} from {} to {}", userId, currentCount, currentCount - 1);
        } else {
            log.warn("⚠️ Cannot decrement post count for user {} - already at 0", userId);
        }
    }

    /**
     * Decrement user's reel count
     * Called by media-service when a reel is deleted
     */
    @Transactional
    @CacheEvict(value = "users", key = "#userId")
    public void decrementReelCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Long currentCount = user.getReelsCount() != null ? user.getReelsCount() : 0L;
        // Prevent negative counts
        if (currentCount > 0) {
            user.setReelsCount(currentCount - 1);
            userRepository.save(user);
            log.info("✅ Decremented reel count for user {} from {} to {}", userId, currentCount, currentCount - 1);
        } else {
            log.warn("⚠️ Cannot decrement reel count for user {} - already at 0", userId);
        }
    }

    /**
     * Increment follower count
     * Called by social-graph-service when someone follows this user
     */
    @Transactional
    @CacheEvict(value = "users", key = "#userId")
    public void incrementFollowerCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Long currentCount = user.getFollowersCount() != null ? user.getFollowersCount() : 0L;
        user.setFollowersCount(currentCount + 1);
        userRepository.save(user);

        log.info("✅ Incremented follower count for user {} from {} to {}", userId, currentCount, currentCount + 1);
    }

    /**
     * Decrement follower count
     * Called by social-graph-service when someone unfollows this user
     */
    @Transactional
    @CacheEvict(value = "users", key = "#userId")
    public void decrementFollowerCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Long currentCount = user.getFollowersCount() != null ? user.getFollowersCount() : 0L;
        if (currentCount > 0) {
            user.setFollowersCount(currentCount - 1);
            userRepository.save(user);
            log.info("✅ Decremented follower count for user {} from {} to {}", userId, currentCount, currentCount - 1);
        } else {
            log.warn("⚠️ Cannot decrement follower count for user {} - already at 0", userId);
        }
    }

    /**
     * Increment following count
     * Called by social-graph-service when this user follows someone
     */
    @Transactional
    @CacheEvict(value = "users", key = "#userId")
    public void incrementFollowingCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Long currentCount = user.getFollowingCount() != null ? user.getFollowingCount() : 0L;
        user.setFollowingCount(currentCount + 1);
        userRepository.save(user);

        log.info("✅ Incremented following count for user {} from {} to {}", userId, currentCount, currentCount + 1);
    }

    /**
     * Decrement following count
     * Called by social-graph-service when this user unfollows someone
     */
    @Transactional
    @CacheEvict(value = "users", key = "#userId")
    public void decrementFollowingCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Long currentCount = user.getFollowingCount() != null ? user.getFollowingCount() : 0L;
        if (currentCount > 0) {
            user.setFollowingCount(currentCount - 1);
            userRepository.save(user);
            log.info("✅ Decremented following count for user {} from {} to {}", userId, currentCount, currentCount - 1);
        } else {
            log.warn("⚠️ Cannot decrement following count for user {} - already at 0", userId);
        }
    }
}

