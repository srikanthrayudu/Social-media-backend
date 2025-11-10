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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class PreferencesService {
    private static final Logger log = LoggerFactory.getLogger(PreferencesService.class);

    private final PreferencesRepository preferencesRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher events;
    private final RestTemplate restTemplate;

    @Value("${feed.base.url:http://localhost:8083}")
    private String feedBaseUrl;

    public PreferencesService(PreferencesRepository preferencesRepository,
                            UserRepository userRepository,
                            ApplicationEventPublisher events,
                            RestTemplate restTemplate) {
        this.preferencesRepository = preferencesRepository;
        this.userRepository = userRepository;
        this.events = events;
        this.restTemplate = restTemplate;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "userPreferences", key = "#userId")
    public PreferencesResponse get(Long userId) {
        UserPreferences prefs = preferencesRepository.findByUser_Id(userId)
                .orElseGet(() -> {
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

    @Async("webhookExecutor")
    private void notifyFeedService(Long userId, Map<String, Double> categoryWeights) {
        try {
            String url = feedBaseUrl + "/users/" + userId + "/categories";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Webhook-Event", "category_weights_updated");
            headers.set("X-Webhook-Source", "user-service");

            Map<String, Object> body = new HashMap<>();
            body.put("categoryWeights", categoryWeights);
            body.put("replace", true);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            restTemplate.postForEntity(url, entity, Void.class);

            log.info("Webhook: Notified Feed Service for user {} categories ({} entries)",
                    userId, categoryWeights.size());
        } catch (Exception ex) {
            log.warn("Webhook: Failed to notify Feed Service for user {}: {}",
                    userId, ex.getMessage());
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
