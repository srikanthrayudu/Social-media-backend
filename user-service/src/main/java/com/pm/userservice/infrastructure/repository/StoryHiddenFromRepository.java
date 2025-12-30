package com.pm.userservice.infrastructure.repository;

import com.pm.userservice.domain.relationships.StoryHiddenFrom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for StoryHiddenFrom entity - normalized story hidden users relationship.
 */
@Repository
public interface StoryHiddenFromRepository extends JpaRepository<StoryHiddenFrom, Long> {

    /**
     * Find all users hidden from a user's stories
     */
    List<StoryHiddenFrom> findByOwner_Id(Long ownerId);

    /**
     * Find all story owners who have hidden a specific user
     */
    List<StoryHiddenFrom> findByHiddenUser_Id(Long hiddenUserId);

    /**
     * Check if a specific hidden relationship exists
     */
    boolean existsByOwner_IdAndHiddenUser_Id(Long ownerId, Long hiddenUserId);

    /**
     * Find a specific hidden relationship
     */
    Optional<StoryHiddenFrom> findByOwner_IdAndHiddenUser_Id(Long ownerId, Long hiddenUserId);

    /**
     * Delete a specific hidden relationship
     */
    void deleteByOwner_IdAndHiddenUser_Id(Long ownerId, Long hiddenUserId);

    /**
     * Count users hidden from stories
     */
    long countByOwner_Id(Long ownerId);

    /**
     * Get all hidden user IDs for a user (for backward compatibility)
     */
    @Query("SELECT s.hiddenUser.id FROM StoryHiddenFrom s WHERE s.owner.id = :userId")
    List<Long> findHiddenUserIdsByOwnerId(@Param("userId") Long userId);

    /**
     * Check if a user can view another user's stories
     */
    @Query("SELECT CASE WHEN COUNT(s) = 0 THEN true ELSE false END FROM StoryHiddenFrom s " +
           "WHERE s.owner.id = :ownerId AND s.hiddenUser.id = :viewerId")
    boolean canViewStories(@Param("ownerId") Long ownerId, @Param("viewerId") Long viewerId);
}

