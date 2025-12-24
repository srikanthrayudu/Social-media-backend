package com.pm.userservice.application.service;

import com.pm.userservice.application.event.UserPreferencesUpdatedEvent;
import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.application.dto.PreferencesRequest;
import com.pm.userservice.application.dto.PreferencesResponse;
import com.pm.userservice.domain.preferences.CategoryWeights;
import com.pm.userservice.domain.preferences.UserPreferences;
import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.repository.UserRepository;
import com.pm.userservice.infrastructure.repository.PreferencesRepository;
import com.pm.userservice.infrastructure.webhook.WebhookEvent;
import com.pm.userservice.infrastructure.webhook.WebhookEventType;
import com.pm.userservice.infrastructure.webhook.WebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class PreferencesService {
    private static final Logger log = LoggerFactory.getLogger(PreferencesService.class);

    private final PreferencesRepository preferencesRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher events;
    private final WebhookService webhookService;

    public PreferencesService(PreferencesRepository preferencesRepository,
                            UserRepository userRepository,
                            ApplicationEventPublisher events,
                            WebhookService webhookService) {
        this.preferencesRepository = preferencesRepository;
        this.userRepository = userRepository;
        this.events = events;
        this.webhookService = webhookService;
    }

    @Transactional
    @Cacheable(value = "userPreferences", key = "#userId")
    public PreferencesResponse get(Long userId) {
        UserPreferences prefs = preferencesRepository.findByUser_Id(userId)
                .orElseGet(() -> {
                    // Create default preferences on first access
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new NotFoundException("User not found"));
                    UserPreferences p = new UserPreferences();
                    p.setUser(user);
                    p.setCategoryWeights(new CategoryWeights());
                    return preferencesRepository.save(p);
                });
        return toResponse(userId, prefs);
    }

    @Transactional
    @CacheEvict(value = "userPreferences", key = "#userId")
    public PreferencesResponse update(Long userId, PreferencesRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        UserPreferences prefs = preferencesRepository.findByUser_Id(userId).orElseGet(() -> {
            UserPreferences p = new UserPreferences();
            p.setUser(user);
            p.setCategoryWeights(new CategoryWeights());
            return p;
        });

        if (req.language() != null) prefs.setLanguage(req.language());
        if (req.notificationsEnabled() != null) prefs.setNotificationsEnabled(req.notificationsEnabled());
        if (req.theme() != null) prefs.setTheme(req.theme());
        if (req.otherSettingsJson() != null) prefs.setOtherSettingsJson(req.otherSettingsJson());

        if (req.categoryWeights() != null) {
            CategoryWeights weights = prefs.getCategoryWeights();
            if (weights == null) {
                weights = new CategoryWeights();
                prefs.setCategoryWeights(weights);
            }
            for (Map.Entry<String, Double> entry : req.categoryWeights().entrySet()) {
                if (entry.getKey() != null && !entry.getKey().isBlank()) {
                    weights.updateWeight(entry.getKey(), entry.getValue());
                }
            }
        }

        UserPreferences saved = preferencesRepository.save(prefs);
        PreferencesResponse resp = toResponse(userId, saved);

        events.publishEvent(new UserPreferencesUpdatedEvent(userId, resp));

        if (req.categoryWeights() != null && !req.categoryWeights().isEmpty()) {
            notifyFeedService(userId, saved.getCategoryWeights().getWeights());
        }

        return resp;
    }

    @Transactional
    @CacheEvict(value = "userPreferences", key = "#userId")
    public PreferencesResponse updateCategoryWeights(Long userId, Map<String, Double> categoryWeights, boolean replace) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        UserPreferences prefs = preferencesRepository.findByUser_Id(userId).orElseGet(() -> {
            UserPreferences p = new UserPreferences();
            p.setUser(user);
            p.setCategoryWeights(new CategoryWeights());
            return p;
        });

        CategoryWeights weights = prefs.getCategoryWeights();
        if (weights == null) {
            weights = new CategoryWeights();
            prefs.setCategoryWeights(weights);
        }

        if (replace) {
            weights.replaceAll(categoryWeights);
        } else {
            for (Map.Entry<String, Double> entry : categoryWeights.entrySet()) {
                if (entry.getKey() != null && !entry.getKey().isBlank()) {
                    weights.updateWeight(entry.getKey(), entry.getValue());
                }
            }
        }

        UserPreferences saved = preferencesRepository.save(prefs);
        PreferencesResponse resp = toResponse(userId, saved);

        notifyFeedService(userId, weights.getWeights());

        return resp;
    }

    @Transactional(readOnly = true)
    public Map<String, Double> getCategoryWeights(Long userId) {
        UserPreferences prefs = preferencesRepository.findByUser_Id(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new NotFoundException("User not found"));
                    UserPreferences p = new UserPreferences();
                    p.setUser(user);
                    p.setCategoryWeights(new CategoryWeights());
                    return preferencesRepository.save(p);
                });

        CategoryWeights weights = prefs.getCategoryWeights();
        return weights != null ? weights.getCopy() : new HashMap<>();
    }

    private void notifyFeedService(Long userId, Map<String, Double> categoryWeights) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("categoryWeights", categoryWeights);
        payload.put("replace", true);

        WebhookEvent event = new WebhookEvent(
            WebhookEventType.CATEGORY_WEIGHTS_UPDATED.getValue(),
            userId,
            payload
        );

        webhookService.sendToFeedService(event);
        log.debug("Webhook queued for user {} category weights update", userId);
    }

    /**
     * Initialize default preferences for a newly created user.
     * This ensures that users have default category weights set up immediately upon registration.
     * Called during user creation/registration flow.
     *
     * @param userId The user ID
     */
    @Transactional
    public void initializeDefaultPreferences(Long userId) {
        try {
            // Check if preferences already exist
            if (preferencesRepository.findByUser_Id(userId).isPresent()) {
                log.debug("Preferences already exist for user {}, skipping initialization", userId);
                return;
            }

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new NotFoundException("User not found"));

            UserPreferences prefs = new UserPreferences();
            prefs.setUser(user);
            // CategoryWeights constructor automatically creates default 15 categories with equal weights
            prefs.setCategoryWeights(new CategoryWeights());

            preferencesRepository.save(prefs);

            log.info("✅ Initialized default preferences with {} category weights for user {}",
                    prefs.getCategoryWeights().getWeights().size(), userId);

            // Notify feed service about the new user's default category weights
            notifyFeedService(userId, prefs.getCategoryWeights().getWeights());

        } catch (Exception e) {
            log.error("❌ Failed to initialize default preferences for user {}: {}", userId, e.getMessage(), e);
            // Don't throw - we don't want to fail user creation if preferences initialization fails
        }
    }

    private static PreferencesResponse toResponse(Long userId, UserPreferences p) {
        Map<String, Double> weights = p.getCategoryWeights() != null
            ? p.getCategoryWeights().getCopy()
            : new HashMap<>();

        return new PreferencesResponse(
                userId,
                p.getLanguage(),
                p.isNotificationsEnabled(),
                p.getTheme(),
                p.getOtherSettingsJson(),
                weights,
                p.getUpdatedAt()
        );
    }
}
