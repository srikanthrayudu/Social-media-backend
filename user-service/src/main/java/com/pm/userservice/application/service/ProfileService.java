package com.pm.userservice.application.service;

import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.infrastructure.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final UserRepository userRepository;

    public ProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse get(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public ProfileResponse getByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toResponse(user);
    }

    @Transactional
    public ProfileResponse update(Long userId, ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (request.name != null) {
            user.setName(request.name);
        }
        if (request.avatarUrl != null) {
            user.setAvatarUrl(request.avatarUrl);
        }
        if (request.bio != null) {
            user.setBio(request.bio);
        }

        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    private ProfileResponse toResponse(User user) {
        return new ProfileResponse(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.getAvatarUrl(),
                user.getBio(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public static record ProfileResponse(
            Long id,
            String name,
            String username,
            String email,
            String avatarUrl,
            String bio,
            java.time.Instant createdAt,
            java.time.Instant updatedAt
    ) {}

    public static class ProfileUpdateRequest {
        public String name;
        public String avatarUrl;
        public String bio;
    }
}

