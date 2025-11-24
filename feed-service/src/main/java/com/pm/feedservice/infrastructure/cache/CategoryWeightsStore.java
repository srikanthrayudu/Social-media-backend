package com.pm.feedservice.infrastructure.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple in-memory store for user category weights in Feed Service.
 * In production, back this with Redis or a database table.
 */
@Component
public class CategoryWeightsStore {
    private static final Logger log = LoggerFactory.getLogger(CategoryWeightsStore.class);

    private final Map<Long, Map<String, Double>> store = new HashMap<>();

    public synchronized Map<String, Double> get(Long userId) {
        return store.getOrDefault(userId, Collections.emptyMap());
    }

    public synchronized void replace(Long userId, Map<String, Double> newMap) {
        Map<String, Double> m = newMap != null ? new HashMap<>(newMap) : new HashMap<>();
        store.put(userId, m);
        log.info("Feed Service: replaced category weights for user {} with {} entries", userId, m.size());
    }

    public synchronized void merge(Long userId, Map<String, Double> patch) {
        if (patch == null || patch.isEmpty()) return;
        Map<String, Double> current = new HashMap<>(store.getOrDefault(userId, Collections.emptyMap()));
        for (Map.Entry<String, Double> e : patch.entrySet()) {
            if (e.getKey() == null || e.getKey().isBlank()) continue;
            current.put(e.getKey(), e.getValue());
        }
        store.put(userId, current);
        log.info("Feed Service: merged category weights for user {} now {} entries", userId, current.size());
    }

    public synchronized void remove(Long userId) {
        store.remove(userId);
        log.info("Feed Service: removed category weights for user {}", userId);
    }
}

