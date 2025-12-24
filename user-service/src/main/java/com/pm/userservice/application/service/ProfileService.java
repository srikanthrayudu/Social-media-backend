package com.pm.userservice.application.service;

import com.pm.userservice.application.dto.PrivateProfileResponse;
import com.pm.userservice.application.dto.PublicProfileResponse;
import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.infrastructure.repository.UserRepository;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Profile service with privacy-aware responses
 * - Public profiles show limited information (no email, phone, birthdate)
 * - Private profiles show full information (only for viewing your own profile)
 */
@Service
@Observed(name = "profile.service")
public class ProfileService {

    private final UserRepository userRepository;

    public ProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Get public profile - returns limited information visible to other users
     */
    @Transactional(readOnly = true)
    public PublicProfileResponse getPublicProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toPublicResponse(user);
    }

    /**
     * Get public profile by username
     */
    @Transactional(readOnly = true)
    public PublicProfileResponse getPublicProfileByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toPublicResponse(user);
    }

    /**
     * Get private profile - returns full information including sensitive data
     * Only use this when user is viewing their own profile
     */
    @Transactional(readOnly = true)
    public PrivateProfileResponse getPrivateProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toPrivateResponse(user);
    }

    /**
     * Update user profile
     * Returns private response with all updated data
     */
    @Transactional

    public PrivateProfileResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (request.name() != null) {
            user.setName(request.name());
        }
        if (request.avatarUrl() != null) {
            user.setAvatarUrl(request.avatarUrl());
        }
        if (request.bio() != null) {
            user.setBio(request.bio());
        }
        if (request.pronouns() != null) {
            user.setPronouns(request.pronouns());
        }
        if (request.websiteLink() != null) {
            user.setWebsiteLink(request.websiteLink());
        }
        if (request.displayName() != null) {
            user.setDisplayName(request.displayName());
        }
        if (request.gender() != null) {
            user.setGender(request.gender());
        }
        if (request.phoneNumber() != null) {
            user.setPhoneNumber(request.phoneNumber());
        }
        if (request.dateOfBirth() != null) {
            user.setDateOfBirth(request.dateOfBirth());
        }
        if (request.storyHighlights() != null) {
            user.setStoryHighlights(request.storyHighlights());
        }

        User saved = userRepository.save(user);
        return toPrivateResponse(saved);
    }

    /**
     * Convert User entity to public profile response (no sensitive data)
     */
    private PublicProfileResponse toPublicResponse(User user) {
        return new PublicProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                user.getBio(),
                user.getPronouns(),
                user.getWebsiteLink(),
                user.getGender(),
                user.getStoryHighlights(),
                user.getPostsCount(),
                user.getReelsCount(),
                user.getFollowersCount(),
                user.getFollowingCount(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }

    /**
     * Convert User entity to private profile response (includes sensitive data)
     */
    private PrivateProfileResponse toPrivateResponse(User user) {
        return new PrivateProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getEmail(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                user.getBio(),
                user.getPronouns(),
                user.getWebsiteLink(),
                user.getGender(),
                user.getPhoneNumber(),
                user.getDateOfBirth(),
                user.getStoryHighlights(),
                user.getPostsCount(),
                user.getReelsCount(),
                user.getFollowersCount(),
                user.getFollowingCount(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }

    /**
     * Request DTO for profile updates
     */
    public record ProfileUpdateRequest(
            String name,
            String avatarUrl,
            String bio,
            String pronouns,
            String websiteLink,
            String displayName,
            String gender,
            String phoneNumber,
            java.time.LocalDate dateOfBirth,
            java.util.List<String> storyHighlights) {
    }

    // ===== DEPRECATED METHODS (backward compatibility) =====

    /**
     * @deprecated Use getPublicProfile() instead
     */
    @Deprecated
    @Transactional(readOnly = true)
    public ProfileResponse get(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toOldResponse(user);
    }

    /**
     * @deprecated Use getPublicProfileByUsername() instead
     */
    @Deprecated
    @Transactional(readOnly = true)
    public ProfileResponse getByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toOldResponse(user);
    }

    /**
     * @deprecated Use updateProfile() instead
     */
    @Deprecated
    @Transactional
    public ProfileResponse update(Long userId, ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // ... apply updates same as updateProfile ...
        if (request.name() != null)
            user.setName(request.name());
        if (request.avatarUrl() != null)
            user.setAvatarUrl(request.avatarUrl());
        if (request.bio() != null)
            user.setBio(request.bio());
        if (request.pronouns() != null)
            user.setPronouns(request.pronouns());
        if (request.websiteLink() != null)
            user.setWebsiteLink(request.websiteLink());
        if (request.displayName() != null)
            user.setDisplayName(request.displayName());
        if (request.gender() != null)
            user.setGender(request.gender());
        if (request.phoneNumber() != null)
            user.setPhoneNumber(request.phoneNumber());
        if (request.dateOfBirth() != null)
            user.setDateOfBirth(request.dateOfBirth());
        if (request.storyHighlights() != null)
            user.setStoryHighlights(request.storyHighlights());

        User saved = userRepository.save(user);
        return toOldResponse(saved);
    }

    private ProfileResponse toOldResponse(User user) {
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
                user.getUpdatedAt());
    }

    /**
     * @deprecated Old response format - will be removed in future version
     */
    @Deprecated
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
            Long postsCount,
            Long reelsCount,
            Long followersCount,
            Long followingCount,
            java.time.Instant createdAt,
            java.time.Instant updatedAt) {
    }
}
