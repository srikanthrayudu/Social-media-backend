package com.pm.userservice.application.service;

import com.pm.userservice.application.dto.PreferencesResponse;
import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.application.dto.UserDtos;
import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final RestTemplate restTemplate;
    private final PreferencesService preferencesService;
    private final SettingsService settingsService;
    private final PriorityService priorityService;
    private final EntityManager entityManager;

    public UserService(UserRepository userRepository,
                      RestTemplate restTemplate,
                      PreferencesService preferencesService,
                      SettingsService settingsService,
                      PriorityService priorityService,
                      EntityManager entityManager) {
        this.userRepository = userRepository;
        this.restTemplate = restTemplate;
        this.preferencesService = preferencesService;
        this.settingsService = settingsService;
        this.priorityService = priorityService;
        this.entityManager = entityManager;
    }

    @Transactional
    public UserDtos.UserResponse create(UserDtos.CreateUserRequest req) {
        userRepository.findByEmail(req.email).ifPresent(u -> {
            throw new DataIntegrityViolationException("Email already in use");
        });
        userRepository.findByUsername(req.username).ifPresent(u -> {
            throw new DataIntegrityViolationException("Username already in use");
        });

        User u = new User();

        // If ID is provided (e.g., from Auth Service sync), use it instead of auto-generating
        if (req.id != null) {
            // Check if user with this ID already exists
            if (userRepository.existsById(req.id)) {
                throw new DataIntegrityViolationException("User ID already exists");
            }
            u.setId(req.id);
            log.info("Creating user with provided ID: {} (username: {})", req.id, req.username);
        } else {
            // Generate next ID from sequence manually
            Long nextId = getNextUserId();
            u.setId(nextId);
            log.info("Creating user with generated ID: {} (username: {})", nextId, req.username);
        }

        u.setName(req.name);
        u.setEmail(req.email);
        u.setUsername(req.username);
        u.setAvatarUrl(req.avatarUrl);
        u.setDemoUser(req.demoUser);

        // Set displayName to name if not already set
        if (u.getDisplayName() == null || u.getDisplayName().isBlank()) {
            u.setDisplayName(req.name);
        }

        // Use repository.save() for all cases now that we removed @GeneratedValue
        User saved = userRepository.save(u);
        log.info("✅ User created with ID: {}", saved.getId());

        // Initialize default preferences, settings, and priority
        initializeUserDefaults(saved.getId());

        return toResponse(saved);
    }

    /**
     * Gets the next user ID from the database sequence
     */
    private Long getNextUserId() {
        try {
            Number nextVal = (Number) entityManager.createNativeQuery(
                "SELECT nextval('users_id_seq')"
            ).getSingleResult();
            return nextVal.longValue();
        } catch (Exception e) {
            // If sequence doesn't exist (e.g., fresh database), start from 1
            log.warn("Could not get next sequence value, using max ID + 1: {}", e.getMessage());
            Long maxId = userRepository.findMaxId();
            return (maxId != null ? maxId : 0L) + 1;
        }
    }

    /**
     * Initializes default values for all user-related tables.
     * This is called automatically when a new user is created via Auth Service sync.
     *
     * @param userId The user ID
     */
    private void initializeUserDefaults(Long userId) {
        try {
            // Initialize UserPreferences with defaults
            log.debug("Initializing preferences for user {}", userId);
            preferencesService.get(userId); // This will auto-create with defaults if not exists

            // Initialize UserSettings with defaults
            log.debug("Initializing settings for user {}", userId);
            settingsService.getUserSettings(userId); // This will auto-create with defaults if not exists

            // Initialize UserPriority with 15 equal category weights
            log.debug("Initializing priority for user {}", userId);
            priorityService.initializeDefaultPriorities(userId);

            log.info("✅ Successfully initialized all default values for user {}", userId);
        } catch (Exception e) {
            log.error("❌ Error initializing default values for user {}: {}", userId, e.getMessage());
            // Don't fail user creation if initialization fails
        }
    }

    @Transactional(readOnly = true)
    public UserDtos.UserResponse get(Long id) {
        User u = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        return toResponse(u);
    }

    @Transactional
    public UserDtos.UserResponse update(Long id, UserDtos.UpdateUserRequest req) {
        User u = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));

        // Update basic fields
        u.setName(req.name);

        // Update optional profile fields
        if (req.avatarUrl != null) u.setAvatarUrl(req.avatarUrl);
        if (req.bio != null) u.setBio(req.bio);
        if (req.pronouns != null) u.setPronouns(req.pronouns);
        if (req.websiteLink != null) u.setWebsiteLink(req.websiteLink);
        if (req.displayName != null) u.setDisplayName(req.displayName);
        if (req.gender != null) u.setGender(req.gender);
        if (req.phoneNumber != null) u.setPhoneNumber(req.phoneNumber);
        if (req.dateOfBirth != null) u.setDateOfBirth(req.dateOfBirth);
        if (req.storyHighlights != null) u.setStoryHighlights(req.storyHighlights);
        if (req.demoUser != null) u.setDemoUser(req.demoUser);

        User saved = userRepository.save(u);
        log.info("✅ User {} profile updated", id);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public UserDtos.CategoryWeightsResponse getCategoryWeights(Long userId) {
        // Verify user exists
        userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));

        // Get category weights from preferences
        PreferencesResponse prefs = preferencesService.get(userId);
        Map<String, Double> map = prefs.categoryWeights();
        if (map == null) map = new HashMap<>();
        return new UserDtos.CategoryWeightsResponse(userId, Map.copyOf(map));
    }

    @Transactional
    public UserDtos.CategoryWeightsResponse updateCategoryWeights(Long userId, UserDtos.UpdateCategoryWeightsRequest req) {
        // Verify user exists
        User u = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));

        // Delegate to PreferencesService for category weights management
        boolean replace = req.replace != null ? req.replace : false;
        preferencesService.updateCategoryWeights(userId, req.categoryWeights, replace);

        // Get updated category weights from preferences
        PreferencesResponse updatedPrefs = preferencesService.get(userId);
        Map<String, Double> categoryWeights = updatedPrefs.categoryWeights();

        // Notify Feed Service about the update
        try {
            String baseUrl = System.getProperty("feed.baseUrl", System.getenv().getOrDefault("FEED_BASE_URL", "http://localhost:8083"));
            String url = baseUrl + "/users/" + u.getId() + "/categories";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> body = new HashMap<>();
            body.put("categoryWeights", categoryWeights);
            body.put("replace", true);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            restTemplate.postForEntity(url, entity, Void.class);
            log.info("User Service notified Feed Service for user {} categories ({} entries)", u.getId(), categoryWeights.size());
        } catch (Exception ex) {
            log.warn("User Service failed to notify Feed Service for user {}: {}", u.getId(), ex.getMessage());
        }

        return new UserDtos.CategoryWeightsResponse(u.getId(), Map.copyOf(categoryWeights));
    }

    private static UserDtos.UserResponse toResponse(User u) {
        return new UserDtos.UserResponse(
                u.getId(),
                u.getName(),
                u.getEmail(),
                u.getUsername(),
                u.getAvatarUrl(),
                u.getBio(),
                u.getPronouns(),
                u.getWebsiteLink(),
                u.getDisplayName(),
                u.getGender(),
                u.getPhoneNumber(),
                u.getDateOfBirth(),
                u.getStoryHighlights(),
                u.getPostsCount(),
                u.getReelsCount(),
                u.getFollowersCount(),
                u.getFollowingCount(),
                u.isDemoUser(),
                u.getCreatedAt(),
                u.getUpdatedAt()
        );
    }

    /**
     * Check if user exists by ID
     */
    public boolean exists(Long userId) {
        return userRepository.existsById(userId);
    }

    /**
     * Find user by ID
     */
    public UserDtos.UserResponse findById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        return toResponse(user);
    }

    /**
     * Get user upload quota information
     * Returns default quota for now - can be enhanced with actual quota tracking
     */
    public com.pm.userservice.infrastructure.controller.UserQuotaDTO getUserQuota(Long userId) {
        // Verify user exists
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found: " + userId);
        }

        // Return default quota (can be enhanced with actual quota tracking)
        com.pm.userservice.infrastructure.controller.UserQuotaDTO quota =
            new com.pm.userservice.infrastructure.controller.UserQuotaDTO();
        quota.setUserId(userId);
        return quota;
    }
}

