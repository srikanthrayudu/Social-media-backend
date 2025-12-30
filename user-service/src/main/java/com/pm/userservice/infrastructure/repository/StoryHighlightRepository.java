package com.pm.userservice.infrastructure.repository;

import com.pm.userservice.domain.profile.StoryHighlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for StoryHighlight entity - normalized story highlights storage.
 */
@Repository
public interface StoryHighlightRepository extends JpaRepository<StoryHighlight, Long> {

    /**
     * Find all active highlights for a user ordered by sort order
     */
    @Query("SELECT h FROM StoryHighlight h WHERE h.user.id = :userId AND h.isActive = true ORDER BY h.sortOrder")
    List<StoryHighlight> findActiveByUserId(@Param("userId") Long userId);

    /**
     * Find all highlights for a user (including inactive)
     */
    List<StoryHighlight> findByUser_IdOrderBySortOrder(Long userId);

    /**
     * Find a specific highlight
     */
    Optional<StoryHighlight> findByIdAndUser_Id(Long id, Long userId);

    /**
     * Delete all highlights for a user
     */
    void deleteByUser_Id(Long userId);

    /**
     * Count active highlights for a user
     */
    @Query("SELECT COUNT(h) FROM StoryHighlight h WHERE h.user.id = :userId AND h.isActive = true")
    long countActiveByUserId(@Param("userId") Long userId);

    /**
     * Get titles of active highlights (for backward compatibility)
     */
    @Query("SELECT h.title FROM StoryHighlight h WHERE h.user.id = :userId AND h.isActive = true ORDER BY h.sortOrder")
    List<String> findActiveTitlesByUserId(@Param("userId") Long userId);

    /**
     * Update sort order
     */
    @Modifying
    @Query("UPDATE StoryHighlight h SET h.sortOrder = :sortOrder WHERE h.id = :id AND h.user.id = :userId")
    int updateSortOrder(@Param("id") Long id, @Param("userId") Long userId, @Param("sortOrder") Integer sortOrder);

    /**
     * Toggle active status
     */
    @Modifying
    @Query("UPDATE StoryHighlight h SET h.isActive = :isActive WHERE h.id = :id AND h.user.id = :userId")
    int updateActiveStatus(@Param("id") Long id, @Param("userId") Long userId, @Param("isActive") Boolean isActive);

    /**
     * Get max sort order for a user
     */
    @Query("SELECT COALESCE(MAX(h.sortOrder), 0) FROM StoryHighlight h WHERE h.user.id = :userId")
    int findMaxSortOrderByUserId(@Param("userId") Long userId);
}

