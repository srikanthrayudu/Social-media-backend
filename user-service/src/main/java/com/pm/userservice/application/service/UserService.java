package com.pm.userservice.application.service;

import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.application.dto.UserDtos;
import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.repository.UserRepository;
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

    public UserService(UserRepository userRepository, RestTemplate restTemplate) {
        this.userRepository = userRepository;
        this.restTemplate = restTemplate;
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
        u.setName(req.name);
        u.setEmail(req.email);
        u.setUsername(req.username);
        u.setAvatarUrl(req.avatarUrl);
        u.setDemoUser(req.demoUser);
        User saved = userRepository.save(u);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public UserDtos.UserResponse get(Long id) {
        User u = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        return toResponse(u);
    }

    @Transactional
    public UserDtos.UserResponse update(Long id, UserDtos.UpdateUserRequest req) {
        User u = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        u.setName(req.name);
        if (req.avatarUrl != null) u.setAvatarUrl(req.avatarUrl);
        if (req.demoUser != null) u.setDemoUser(req.demoUser);
        return toResponse(u);
    }

    @Transactional(readOnly = true)
    public UserDtos.CategoryWeightsResponse getCategoryWeights(Long userId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        Map<String, Double> map = u.getCategoryWeights();
        if (map == null) map = new HashMap<>();
        return new UserDtos.CategoryWeightsResponse(u.getId(), Map.copyOf(map));
    }

    @Transactional
    public UserDtos.CategoryWeightsResponse updateCategoryWeights(Long userId, UserDtos.UpdateCategoryWeightsRequest req) {
        User u = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        Map<String, Double> current = u.getCategoryWeights();
        if (current == null) current = new HashMap<>();
        Map<String, Double> incoming = req.categoryWeights != null ? new HashMap<>(req.categoryWeights) : new HashMap<>();
        boolean replace = req.replace != null ? req.replace : false;
        if (replace) {
            u.setCategoryWeights(incoming);
        } else {
            for (Map.Entry<String, Double> e : incoming.entrySet()) {
                if (e.getKey() == null || e.getKey().isBlank()) continue;
                current.put(e.getKey(), e.getValue());
            }
            u.setCategoryWeights(current);
        }

        try {
            String baseUrl = System.getProperty("feed.baseUrl", System.getenv().getOrDefault("FEED_BASE_URL", "http://localhost:8083"));
            String url = baseUrl + "/users/" + u.getId() + "/categories";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> body = new HashMap<>();
            body.put("categoryWeights", u.getCategoryWeights());
            body.put("replace", true);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            restTemplate.postForEntity(url, entity, Void.class);
            log.info("User Service notified Feed Service for user {} categories ({} entries)", u.getId(), u.getCategoryWeights().size());
        } catch (Exception ex) {
            log.warn("User Service failed to notify Feed Service for user {}: {}", u.getId(), ex.getMessage());
        }

        return new UserDtos.CategoryWeightsResponse(u.getId(), Map.copyOf(u.getCategoryWeights()));
    }

    private static UserDtos.UserResponse toResponse(User u) {
        return new UserDtos.UserResponse(
                u.getId(), u.getName(), u.getEmail(), u.getUsername(), u.getAvatarUrl(),
                u.isDemoUser(), u.getCreatedAt(), u.getUpdatedAt()
        );
    }
}

