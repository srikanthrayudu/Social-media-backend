package com.pm.userservice.application.service;

import com.pm.userservice.application.dto.UserDtos;
import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.infrastructure.repository.UserRepository;
import com.pm.userservice.infrastructure.webhook.UserSyncWebhookService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserSyncWebhookService userSyncWebhookService;
    private final PreferencesService preferencesService;

    public UserService(UserRepository userRepository,
                       UserSyncWebhookService userSyncWebhookService,
                       PreferencesService preferencesService) {
        this.userRepository = userRepository;
        this.userSyncWebhookService = userSyncWebhookService;
        this.preferencesService = preferencesService;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "users", key = "#id")
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public boolean exists(Long id) {
        return userRepository.existsById(id);
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: " + email));
    }

    @Transactional(readOnly = true)
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found with username: " + username));
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    @CacheEvict(value = "users", key = "#result.id")
    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DataIntegrityViolationException("Email already exists: " + user.getEmail());
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new DataIntegrityViolationException("Username already exists: " + user.getUsername());
        }
        User savedUser = userRepository.save(user);

        // Initialize default preferences with category weights
        preferencesService.initializeDefaultPreferences(savedUser.getId());

        try {
            userSyncWebhookService.sendUserCreatedEvent(savedUser);
        } catch (Exception e) {
            // Log error but don't fail transaction
            // In a real system, we might want to use an outbox pattern or message queue
            System.err.println("Failed to send user created webhook: " + e.getMessage());
        }
        return savedUser;
    }

    @Transactional
    public User create(UserDtos.CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DataIntegrityViolationException("Email already exists: " + request.email());
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new DataIntegrityViolationException("Username already exists: " + request.username());
        }

        User user = new User();

        // Set ID from auth-service to keep them in sync
        if (request.id() != null) {
            user.setId(request.id());
        }

        user.setName(request.name());
        user.setEmail(request.email());
        user.setUsername(request.username());
        user.setAvatarUrl(request.avatarUrl());
        user.setDemoUser(request.demoUser() != null ? request.demoUser() : false);

        User savedUser = userRepository.save(user);

        // Initialize default preferences with category weights
        preferencesService.initializeDefaultPreferences(savedUser.getId());

        try {
            userSyncWebhookService.sendUserCreatedEvent(savedUser);
        } catch (Exception e) {
            System.err.println("Failed to send user created webhook: " + e.getMessage());
        }
        return savedUser;
    }

    @Transactional(readOnly = true)
    public UserDtos.UserQuotaResponse getUserQuota(Long userId) {
        User user = getUserById(userId);
        return new UserDtos.UserQuotaResponse(
            userId,
            user.getPostsCount() != null ? user.getPostsCount() : 0L,
            user.getMaxPostsQuota() != null ? user.getMaxPostsQuota() : 2000L,
            user.getReelsCount() != null ? user.getReelsCount() : 0L,
            user.getMaxReelsQuota() != null ? user.getMaxReelsQuota() : 2000L
        );
    }

    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public User updateUser(Long id, User userDetails) {
        User user = getUserById(id);

        if (userDetails.getName() != null) {
            user.setName(userDetails.getName());
        }
        if (userDetails.getEmail() != null && !userDetails.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(userDetails.getEmail())) {
                throw new DataIntegrityViolationException("Email already exists: " + userDetails.getEmail());
            }
            user.setEmail(userDetails.getEmail());
        }
        if (userDetails.getAvatarUrl() != null) {
            user.setAvatarUrl(userDetails.getAvatarUrl());
        }

        return userRepository.save(user);
    }

    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    // Helper method to convert User to UserResponse
    public static UserDtos.UserResponse toUserResponse(User user) {
        return new UserDtos.UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getUsername(),
            user.getAvatarUrl(),
            user.getBio(),
            user.getPronouns(),
            user.getWebsiteLink(),
            user.getDisplayName(),
            user.getGender(),
            user.getPhoneNumber(),
            user.getDateOfBirth(),
            user.getStoryHighlights(),
            user.getPostsCount(),
            user.getReelsCount(),
            user.getFollowersCount(),
            user.getFollowingCount(),
            user.isDemoUser(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}

