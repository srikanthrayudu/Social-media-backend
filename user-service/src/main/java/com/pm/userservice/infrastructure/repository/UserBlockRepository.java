package com.pm.userservice.infrastructure.repository;

import com.pm.userservice.domain.relationships.UserBlock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for UserBlock entity - normalized blocked users relationship.
 */
@Repository
public interface UserBlockRepository extends JpaRepository<UserBlock, Long> {

    /**
     * Find all users blocked by a specific user
     */
    Page<UserBlock> findByBlocker_Id(Long blockerId, Pageable pageable);

    List<UserBlock> findByBlocker_Id(Long blockerId);

    /**
     * Find all users who blocked a specific user
     */
    List<UserBlock> findByBlocked_Id(Long blockedId);

    /**
     * Check if a specific block relationship exists
     */
    boolean existsByBlocker_IdAndBlocked_Id(Long blockerId, Long blockedId);

    /**
     * Find a specific block relationship
     */
    Optional<UserBlock> findByBlocker_IdAndBlocked_Id(Long blockerId, Long blockedId);

    /**
     * Delete a specific block relationship
     */
    void deleteByBlocker_IdAndBlocked_Id(Long blockerId, Long blockedId);

    /**
     * Count users blocked by a specific user
     */
    long countByBlocker_Id(Long blockerId);

    /**
     * Get all blocked user IDs for a user (for backward compatibility)
     */
    @Query("SELECT b.blocked.id FROM UserBlock b WHERE b.blocker.id = :userId")
    List<Long> findBlockedUserIdsByBlockerId(@Param("userId") Long userId);

    /**
     * Check if either user has blocked the other (bidirectional check)
     */
    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM UserBlock b " +
           "WHERE (b.blocker.id = :userId1 AND b.blocked.id = :userId2) " +
           "OR (b.blocker.id = :userId2 AND b.blocked.id = :userId1)")
    boolean existsBidirectionalBlock(@Param("userId1") Long userId1, @Param("userId2") Long userId2);
}

