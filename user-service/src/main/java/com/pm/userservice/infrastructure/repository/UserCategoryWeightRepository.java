package com.pm.userservice.infrastructure.repository;

import com.pm.userservice.domain.preferences.UserCategoryWeight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository for UserCategoryWeight entity - normalized category weights storage.
 */
@Repository
public interface UserCategoryWeightRepository extends JpaRepository<UserCategoryWeight, Long> {

    /**
     * Find all category weights for a user
     */
    List<UserCategoryWeight> findByUser_Id(Long userId);

    /**
     * Find a specific category weight for a user
     */
    Optional<UserCategoryWeight> findByUser_IdAndCategoryCode(Long userId, String categoryCode);

    /**
     * Check if a weight exists for a user and category
     */
    boolean existsByUser_IdAndCategoryCode(Long userId, String categoryCode);

    /**
     * Delete all weights for a user
     */
    void deleteByUser_Id(Long userId);

    /**
     * Delete a specific weight
     */
    void deleteByUser_IdAndCategoryCode(Long userId, String categoryCode);

    /**
     * Get top N categories by weight for a user
     */
    @Query("SELECT w FROM UserCategoryWeight w WHERE w.user.id = :userId ORDER BY w.weight DESC")
    List<UserCategoryWeight> findTopCategoriesByUserId(@Param("userId") Long userId);

    /**
     * Update weight for a specific category
     */
    @Modifying
    @Query("UPDATE UserCategoryWeight w SET w.weight = :weight, w.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE w.user.id = :userId AND w.categoryCode = :categoryCode")
    int updateWeight(@Param("userId") Long userId, @Param("categoryCode") String categoryCode,
                     @Param("weight") BigDecimal weight);

    /**
     * Increment interaction count for a category
     */
    @Modifying
    @Query("UPDATE UserCategoryWeight w SET w.interactionCount = w.interactionCount + 1, " +
           "w.lastInteractionAt = CURRENT_TIMESTAMP, w.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE w.user.id = :userId AND w.categoryCode = :categoryCode")
    int incrementInteractionCount(@Param("userId") Long userId, @Param("categoryCode") String categoryCode);

    /**
     * Get categories with weights above threshold
     */
    @Query("SELECT w FROM UserCategoryWeight w WHERE w.user.id = :userId AND w.weight >= :threshold " +
           "ORDER BY w.weight DESC")
    List<UserCategoryWeight> findByUserIdAndWeightGreaterThan(@Param("userId") Long userId,
                                                              @Param("threshold") BigDecimal threshold);

    /**
     * Get sum of all weights for normalization check
     */
    @Query("SELECT COALESCE(SUM(w.weight), 0) FROM UserCategoryWeight w WHERE w.user.id = :userId")
    BigDecimal sumWeightsByUserId(@Param("userId") Long userId);

    /**
     * Batch insert default weights for a user
     */
    @Modifying
    @Query(value = "INSERT INTO user_category_weights (user_id, category_code, weight, interaction_count, created_at, updated_at) " +
           "SELECT :userId, cc.code, :defaultWeight, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP " +
           "FROM content_categories cc WHERE cc.is_active = true " +
           "ON CONFLICT (user_id, category_code) DO NOTHING", nativeQuery = true)
    int initializeDefaultWeights(@Param("userId") Long userId, @Param("defaultWeight") BigDecimal defaultWeight);
}

