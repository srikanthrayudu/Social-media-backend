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
        if (request.pronouns != null) {
            user.setPronouns(request.pronouns);
        }
        if (request.websiteLink != null) {
            user.setWebsiteLink(request.websiteLink);
        }
        if (request.displayName != null) {
            user.setDisplayName(request.displayName);
        }
        if (request.gender != null) {
            user.setGender(request.gender);
        }
        if (request.phoneNumber != null) {
            user.setPhoneNumber(request.phoneNumber);
        }
        if (request.dateOfBirth != null) {
            user.setDateOfBirth(request.dateOfBirth);
        }
        if (request.storyHighlights != null) {
            user.setStoryHighlights(request.storyHighlights);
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
            String pronouns,
            String websiteLink,
            String displayName,
            String gender,
            String phoneNumber,
            java.time.LocalDate dateOfBirth,
            java.util.List<String> storyHighlights,
            Integer postsCount,
            Integer reelsCount,
            Integer followersCount,
            Integer followingCount,
            java.time.Instant createdAt,
            java.time.Instant updatedAt
    ) {}

    public static class ProfileUpdateRequest {
        public String name;
        public String avatarUrl;
        public String bio;
        public String pronouns;
        public String websiteLink;
        public String displayName;
        public String gender;
        public String phoneNumber;
        public java.time.LocalDate dateOfBirth;
        public java.util.List<String> storyHighlights;
    }
}

