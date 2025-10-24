# User Service Restructuring Summary

## ✅ Completed Changes

The user-service has been successfully restructured following **Clean Architecture / Hexagonal Architecture** principles.

### New Package Structure

```
user-service/src/main/java/com/pm/userservice/
├── domain/                          # Domain Layer - Business Entities & Controllers
│   ├── user/
│   │   ├── User.java                ✅ Domain entity
│   │   └── UserController.java      ✅ REST API controller
│   ├── profile/
│   │   └── ProfileController.java   ✅ REST API controller
│   ├── account/
│   │   └── AccountController.java   ✅ REST API controller
│   ├── preferences/
│   │   ├── UserPreferences.java     ✅ Domain entity
│   │   ├── CategoryWeights.java     ✅ Embedded value object
│   │   └── PreferencesController.java ✅ REST API controller
│   └── priority/
│       └── UserPriority.java        ✅ Domain entity
│
├── application/                     # Application Layer - Business Logic & DTOs
│   ├── service/
│   │   ├── UserService.java         ✅ Business logic
│   │   ├── ProfileService.java      ⚠️ Needs recreation
│   │   ├── AccountService.java      ⚠️ Needs recreation
│   │   ├── PreferencesService.java  ⚠️ Needs recreation
│   │   └── PriorityService.java     ⚠️ Needs recreation
│   ├── dto/
│   │   ├── UserDtos.java            ✅ User DTOs
│   │   ├── PreferencesRequest.java  ✅ Request DTO
│   │   └── PreferencesResponse.java ✅ Response DTO
│   └── event/
│       ├── UserPreferencesUpdatedEvent.java ✅ Domain event
│       └── UserPriorityUpdatedEvent.java   ⚠️ Needs recreation
│
├── infrastructure/                  # Infrastructure Layer - Technical Details
│   ├── repository/
│   │   ├── UserRepository.java      ✅ JPA repository
│   │   ├── PreferencesRepository.java ✅ JPA repository
│   │   └── UserPriorityRepository.java ✅ JPA repository
│   ├── config/
│   │   ├── SecurityConfig.java      ✅ Security configuration
│   │   ├── RestTemplateConfig.java  ✅ HTTP client config
│   │   ├── OpenApiConfig.java       ✅ Swagger/OpenAPI config
│   │   └── GlobalExceptionHandler.java ✅ Exception handling
│   └── exception/
│       └── NotFoundException.java   ✅ Custom exception
│
└── UserServiceApplication.java      ✅ Spring Boot main class
```

## ⚠️ Files That Need Recreation

Due to file corruption during the automated process, these files need to be manually recreated:

### 1. AccountService.java
**Location:** `application/service/AccountService.java`

```java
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

    public AccountService(UserRepository userRepository) {
        this.userRepository = userRepository;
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
```

### 2. PreferencesService.java
**Location:** `application/service/PreferencesService.java`
```java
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
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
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

    private void notifyFeedService(Long userId, Map<String, Double> categoryWeights) {
        try {
            String baseUrl = System.getProperty("feed.baseUrl",
                System.getenv().getOrDefault("FEED_BASE_URL", "http://localhost:8083"));
            String url = baseUrl + "/users/" + userId + "/categories";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<>();
            body.put("categoryWeights", categoryWeights);
            body.put("replace", true);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            restTemplate.postForEntity(url, entity, Void.class);

            log.info("Preferences Service notified Feed Service for user {} categories ({} entries)",
                    userId, categoryWeights.size());
        } catch (Exception ex) {
            log.warn("Preferences Service failed to notify Feed Service for user {}: {}",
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
```

Continue in next file...

