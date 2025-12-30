package com.pm.userservice.application.service;

import com.pm.userservice.domain.preferences.UserCategoryWeight;
import com.pm.userservice.domain.reference.ContentCategory;
import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.infrastructure.repository.UserCategoryWeightRepository;
import com.pm.userservice.infrastructure.repository.UserRepository;
import com.pm.userservice.infrastructure.webhook.WebhookEvent;
import com.pm.userservice.infrastructure.webhook.WebhookEventType;
import com.pm.userservice.infrastructure.webhook.WebhookService;
import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for managing normalized user category weights.
 * Uses normalized table structure for better querying and performance.
 * All category weights for a user are guaranteed to sum to 100.
 *
 * Notifies feed-service when weights change for feed personalization consistency.
 */
@Service
@Observed(name = "category.weight.service")
public class CategoryWeightService {

    private static final Logger log = LoggerFactory.getLogger(CategoryWeightService.class);

    private final UserCategoryWeightRepository categoryWeightRepository;
    private final UserRepository userRepository;
    private final WebhookService webhookService;

    // Total weight that all categories must sum to (100%)
    public static final BigDecimal TOTAL_WEIGHT = BigDecimal.valueOf(100);
    private static final int WEIGHT_SCALE = 4;
    private static final BigDecimal NORMALIZATION_TOLERANCE = BigDecimal.valueOf(0.01); // Allow 0.01 tolerance

    public CategoryWeightService(UserCategoryWeightRepository categoryWeightRepository,
                                 UserRepository userRepository,
                                 WebhookService webhookService) {
        this.categoryWeightRepository = categoryWeightRepository;
        this.userRepository = userRepository;
        this.webhookService = webhookService;
    }

    /**
     * Get all category weights for a user as a map
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "categoryWeights", key = "#userId")
    public Map<String, Double> getCategoryWeights(Long userId) {
        List<UserCategoryWeight> weights = categoryWeightRepository.findByUser_Id(userId);

        if (weights.isEmpty()) {
            // Initialize default weights if none exist
            initializeDefaultWeights(userId);
            weights = categoryWeightRepository.findByUser_Id(userId);
        }

        return weights.stream()
                .collect(Collectors.toMap(
                        UserCategoryWeight::getCategoryCode,
                        UserCategoryWeight::getWeightAsDouble
                ));
    }

    /**
     * Get category weights as entities (for detailed info including interaction counts)
     */
    @Transactional(readOnly = true)
    public List<UserCategoryWeight> getCategoryWeightEntities(Long userId) {
        return categoryWeightRepository.findByUser_Id(userId);
    }

    /**
     * Get top categories by weight
     */
    @Transactional(readOnly = true)
    public List<UserCategoryWeight> getTopCategories(Long userId, int limit) {
        return categoryWeightRepository.findTopCategoriesByUserId(userId)
                .stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Update or create a single category weight
     */
    @Transactional
    @CacheEvict(value = "categoryWeights", key = "#userId")
    public UserCategoryWeight updateWeight(Long userId, String categoryCode, double weight) {
        validateWeight(weight);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        UserCategoryWeight categoryWeight = categoryWeightRepository
                .findByUser_IdAndCategoryCode(userId, categoryCode)
                .orElseGet(() -> {
                    UserCategoryWeight newWeight = new UserCategoryWeight();
                    newWeight.setUser(user);
                    newWeight.setCategoryCode(categoryCode);
                    return newWeight;
                });

        categoryWeight.setWeight(BigDecimal.valueOf(weight).setScale(WEIGHT_SCALE, RoundingMode.HALF_UP));
        return categoryWeightRepository.save(categoryWeight);
    }

    /**
     * Update multiple category weights (merge mode).
     * After update, weights will be auto-normalized to sum to 100.
     */
    @Transactional
    @CacheEvict(value = "categoryWeights", key = "#userId")
    public Map<String, Double> updateWeights(Long userId, Map<String, Double> weights) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        for (Map.Entry<String, Double> entry : weights.entrySet()) {
            validateWeight(entry.getValue());

            UserCategoryWeight categoryWeight = categoryWeightRepository
                    .findByUser_IdAndCategoryCode(userId, entry.getKey())
                    .orElseGet(() -> {
                        UserCategoryWeight newWeight = new UserCategoryWeight();
                        newWeight.setUser(user);
                        newWeight.setCategoryCode(entry.getKey());
                        return newWeight;
                    });

            categoryWeight.setWeight(BigDecimal.valueOf(entry.getValue()).setScale(WEIGHT_SCALE, RoundingMode.HALF_UP));
            categoryWeightRepository.save(categoryWeight);
        }

        // Auto-normalize to ensure sum is 100
        normalizeWeightsInternal(userId);

        Map<String, Double> result = getCategoryWeightsInternal(userId);

        // Notify feed-service for consistency
        notifyFeedService(userId, result, false);

        return result;
    }

    /**
     * Internal method to get weights without caching (to avoid self-invocation issues)
     */
    private Map<String, Double> getCategoryWeightsInternal(Long userId) {
        List<UserCategoryWeight> weights = categoryWeightRepository.findByUser_Id(userId);
        return weights.stream()
                .collect(Collectors.toMap(
                        UserCategoryWeight::getCategoryCode,
                        UserCategoryWeight::getWeightAsDouble
                ));
    }

    /**
     * Internal normalization method without cache eviction
     */
    private void normalizeWeightsInternal(Long userId) {
        List<UserCategoryWeight> weights = categoryWeightRepository.findByUser_Id(userId);

        if (weights.isEmpty()) return;

        BigDecimal sum = categoryWeightRepository.sumWeightsByUserId(userId);

        if (sum.compareTo(BigDecimal.ZERO) == 0) return;

        BigDecimal sumSoFar = BigDecimal.ZERO;
        for (int i = 0; i < weights.size(); i++) {
            UserCategoryWeight weight = weights.get(i);
            BigDecimal normalizedWeight;

            if (i == weights.size() - 1) {
                normalizedWeight = TOTAL_WEIGHT.subtract(sumSoFar);
            } else {
                normalizedWeight = weight.getWeight()
                        .multiply(TOTAL_WEIGHT)
                        .divide(sum, WEIGHT_SCALE, RoundingMode.HALF_UP);
            }

            weight.setWeight(normalizedWeight);
            categoryWeightRepository.save(weight);
            sumSoFar = sumSoFar.add(normalizedWeight);
        }
    }

    /**
     * Replace all category weights (replace mode).
     * The provided weights MUST sum to 100.
     */
    @Transactional
    @CacheEvict(value = "categoryWeights", key = "#userId")
    public Map<String, Double> replaceWeights(Long userId, Map<String, Double> weights) {
        // Validate individual weights
        for (Map.Entry<String, Double> entry : weights.entrySet()) {
            validateWeight(entry.getValue());
        }

        // Validate that weights sum to 100
        validateWeightsSum(weights);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // Delete all existing weights
        categoryWeightRepository.deleteByUser_Id(userId);

        // Create new weights
        for (Map.Entry<String, Double> entry : weights.entrySet()) {
            UserCategoryWeight categoryWeight = new UserCategoryWeight(user, entry.getKey(), entry.getValue());
            categoryWeightRepository.save(categoryWeight);
        }

        Map<String, Double> result = getCategoryWeightsInternal(userId);

        // Notify feed-service with replace=true for full replacement
        notifyFeedService(userId, result, true);

        return result;
    }

    /**
     * Record an interaction with a category (for ML-based weight updates).
     * This will slightly boost the category weight and re-normalize.
     */
    @Transactional
    @CacheEvict(value = "categoryWeights", key = "#userId")
    public void recordInteraction(Long userId, String categoryCode) {
        if (categoryWeightRepository.existsByUser_IdAndCategoryCode(userId, categoryCode)) {
            categoryWeightRepository.incrementInteractionCount(userId, categoryCode);

            // Optionally boost weight slightly based on interaction
            UserCategoryWeight weight = categoryWeightRepository
                    .findByUser_IdAndCategoryCode(userId, categoryCode)
                    .orElse(null);
            if (weight != null) {
                // Boost by 1% for each interaction (capped)
                BigDecimal boost = BigDecimal.valueOf(1.0);
                BigDecimal newWeight = weight.getWeight().add(boost);
                if (newWeight.compareTo(BigDecimal.valueOf(50)) > 0) {
                    newWeight = BigDecimal.valueOf(50); // Cap at 50%
                }
                weight.setWeight(newWeight);
                categoryWeightRepository.save(weight);

                // Re-normalize to ensure sum is 100
                normalizeWeightsInternal(userId);

                // Notify feed-service of weight change
                Map<String, Double> result = getCategoryWeightsInternal(userId);
                notifyFeedService(userId, result, false);
            }
        } else {
            // Create weight with equal distribution if it doesn't exist
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new NotFoundException("User not found"));

            int categoryCount = ContentCategory.values().length;
            BigDecimal defaultWeight = TOTAL_WEIGHT.divide(BigDecimal.valueOf(categoryCount), WEIGHT_SCALE, RoundingMode.HALF_UP);

            UserCategoryWeight weight = new UserCategoryWeight(user, categoryCode, defaultWeight);
            weight.incrementInteractionCount();
            categoryWeightRepository.save(weight);

            // Re-normalize
            normalizeWeightsInternal(userId);

            // Notify feed-service of new category and weights
            Map<String, Double> result = getCategoryWeightsInternal(userId);
            notifyFeedService(userId, result, false);
        }
    }

    /**
     * Initialize default weights for all categories (equal distribution summing to 100)
     */
    @Transactional
    @CacheEvict(value = "categoryWeights", key = "#userId")
    public void initializeDefaultWeights(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        int categoryCount = ContentCategory.values().length;
        BigDecimal defaultWeight = TOTAL_WEIGHT.divide(BigDecimal.valueOf(categoryCount), WEIGHT_SCALE, RoundingMode.HALF_UP);

        // Calculate remainder to ensure sum is exactly 100
        BigDecimal sumSoFar = BigDecimal.ZERO;
        ContentCategory[] categories = ContentCategory.values();

        for (int i = 0; i < categories.length; i++) {
            ContentCategory category = categories[i];
            if (!categoryWeightRepository.existsByUser_IdAndCategoryCode(userId, category.name())) {
                BigDecimal weight;
                if (i == categories.length - 1) {
                    // Last category gets the remainder to ensure sum is exactly 100
                    weight = TOTAL_WEIGHT.subtract(sumSoFar);
                } else {
                    weight = defaultWeight;
                }
                UserCategoryWeight categoryWeight = new UserCategoryWeight(user, category.name(), weight);
                categoryWeightRepository.save(categoryWeight);
                sumSoFar = sumSoFar.add(weight);
            }
        }

        // Notify feed-service of new default weights
        Map<String, Double> result = getCategoryWeightsInternal(userId);
        notifyFeedService(userId, result, true);
    }

    /**
     * Normalize weights to ensure they sum to exactly 100
     */
    @Transactional
    @CacheEvict(value = "categoryWeights", key = "#userId")
    public void normalizeWeights(Long userId) {
        List<UserCategoryWeight> weights = categoryWeightRepository.findByUser_Id(userId);

        if (weights.isEmpty()) return;

        BigDecimal sum = categoryWeightRepository.sumWeightsByUserId(userId);

        if (sum.compareTo(BigDecimal.ZERO) == 0) return;

        // Normalize each weight proportionally to sum to 100
        BigDecimal sumSoFar = BigDecimal.ZERO;
        for (int i = 0; i < weights.size(); i++) {
            UserCategoryWeight weight = weights.get(i);
            BigDecimal normalizedWeight;

            if (i == weights.size() - 1) {
                // Last weight gets the remainder to ensure exact sum of 100
                normalizedWeight = TOTAL_WEIGHT.subtract(sumSoFar);
            } else {
                normalizedWeight = weight.getWeight()
                        .multiply(TOTAL_WEIGHT)
                        .divide(sum, WEIGHT_SCALE, RoundingMode.HALF_UP);
            }

            weight.setWeight(normalizedWeight);
            categoryWeightRepository.save(weight);
            sumSoFar = sumSoFar.add(normalizedWeight);
        }

        // Notify feed-service of normalized weights
        Map<String, Double> result = getCategoryWeightsInternal(userId);
        notifyFeedService(userId, result, true);
    }

    /**
     * Validate that weights sum to 100 (within tolerance)
     */
    @Transactional(readOnly = true)
    public boolean areWeightsNormalized(Long userId) {
        BigDecimal sum = categoryWeightRepository.sumWeightsByUserId(userId);
        return sum.subtract(TOTAL_WEIGHT).abs().compareTo(NORMALIZATION_TOLERANCE) <= 0;
    }

    /**
     * Get the current sum of all category weights for a user
     */
    @Transactional(readOnly = true)
    public BigDecimal getWeightsSum(Long userId) {
        return categoryWeightRepository.sumWeightsByUserId(userId);
    }

    /**
     * Delete a specific category weight
     */
    @Transactional
    @CacheEvict(value = "categoryWeights", key = "#userId")
    public void deleteWeight(Long userId, String categoryCode) {
        categoryWeightRepository.deleteByUser_IdAndCategoryCode(userId, categoryCode);
    }

    /**
     * Delete all weights for a user
     */
    @Transactional
    @CacheEvict(value = "categoryWeights", key = "#userId")
    public void deleteAllWeights(Long userId) {
        categoryWeightRepository.deleteByUser_Id(userId);
    }

    private void validateWeight(double weight) {
        if (weight < 0 || weight > 100) {
            throw new IllegalArgumentException("Weight must be between 0 and 100");
        }
    }

    /**
     * Validate that a map of weights sums to 100
     */
    private void validateWeightsSum(Map<String, Double> weights) {
        double sum = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        if (Math.abs(sum - 100.0) > 0.01) {
            throw new IllegalArgumentException("Weights must sum to 100. Current sum: " + sum);
        }
    }

    /**
     * Notify feed-service about category weight changes for feed personalization consistency.
     * This ensures the feed-service has the latest weights for content ranking.
     */
    private void notifyFeedService(Long userId, Map<String, Double> categoryWeights, boolean replace) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("categoryWeights", categoryWeights);
            payload.put("replace", replace);
            payload.put("totalWeight", TOTAL_WEIGHT.doubleValue());
            payload.put("isNormalized", true);

            WebhookEvent event = new WebhookEvent(
                WebhookEventType.CATEGORY_WEIGHTS_UPDATED.getValue(),
                userId,
                payload
            );

            webhookService.sendToFeedService(event);
            log.debug("Notified feed-service of category weights update for user {}", userId);
        } catch (Exception e) {
            // Log but don't fail the main operation - eventual consistency is acceptable
            log.error("Failed to notify feed-service of category weights update for user {}: {}",
                userId, e.getMessage());
        }
    }
}

