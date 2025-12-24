package com.pm.userservice.application.service;

import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final UserRepository userRepository;
    private final PreferencesService preferencesService;

    public AccountService(UserRepository userRepository, PreferencesService preferencesService) {
        this.userRepository = userRepository;
        this.preferencesService = preferencesService;
    }

    @Transactional
    public AccountResponse create(AccountCreateRequest request) {
        userRepository.findByEmail(request.email).ifPresent(u -> {
            throw new DataIntegrityViolationException("Email already in use");
        });
        userRepository.findByUsername(request.username).ifPresent(u -> {
            throw new DataIntegrityViolationException("Username already in use");
        });

        User user = new User();
        user.setName(request.name);
        user.setEmail(request.email);
        user.setUsername(request.username);
        user.setAvatarUrl(request.avatarUrl);
        user.setDemoUser(request.demoUser != null ? request.demoUser : false);

        User saved = userRepository.save(user);

        // Initialize default preferences with category weights
        preferencesService.initializeDefaultPreferences(saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public AccountResponse get(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public AccountResponse getByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toResponse(user);
    }

    @Transactional
    public AccountResponse update(Long userId, AccountUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (request.email != null) {
            userRepository.findByEmail(request.email).ifPresent(u -> {
                if (!u.getId().equals(userId)) {
                    throw new DataIntegrityViolationException("Email already in use");
                }
            });
            user.setEmail(request.email);
        }

        if (request.demoUser != null) {
            user.setDemoUser(request.demoUser);
        }

        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    private AccountResponse toResponse(User user) {
        return new AccountResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getUsername(),
                user.getAvatarUrl(),
                user.isDemoUser(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public static record AccountResponse(
            Long id,
            String name,
            String email,
            String username,
            String avatarUrl,
            boolean demoUser,
            java.time.Instant createdAt,
            java.time.Instant updatedAt
    ) {}

    public static class AccountCreateRequest {
        public String name;
        public String email;
        public String username;
        public String avatarUrl;
        public Boolean demoUser;
    }

    public static class AccountUpdateRequest {
        public String email;
        public Boolean demoUser;
    }
}

