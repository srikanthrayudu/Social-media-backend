package com.pm.userservice.infrastructure.repository;

import com.pm.userservice.domain.relationships.UserRestriction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for UserRestriction entity - normalized restricted users relationship.
 */
@Repository
public interface UserRestrictionRepository extends JpaRepository<UserRestriction, Long> {

    /**
     * Find all users restricted by a specific user
     */
    Page<UserRestriction> findByRestrictor_Id(Long restrictorId, Pageable pageable);

    List<UserRestriction> findByRestrictor_Id(Long restrictorId);

    /**
     * Find all users who restricted a specific user
     */
    List<UserRestriction> findByRestricted_Id(Long restrictedId);

    /**
     * Check if a specific restriction relationship exists
     */
    boolean existsByRestrictor_IdAndRestricted_Id(Long restrictorId, Long restrictedId);

    /**
     * Find a specific restriction relationship
     */
    Optional<UserRestriction> findByRestrictor_IdAndRestricted_Id(Long restrictorId, Long restrictedId);

    /**
     * Delete a specific restriction relationship
     */
    void deleteByRestrictor_IdAndRestricted_Id(Long restrictorId, Long restrictedId);

    /**
     * Count users restricted by a specific user
     */
    long countByRestrictor_Id(Long restrictorId);

    /**
     * Get all restricted user IDs for a user (for backward compatibility)
     */
    @Query("SELECT r.restricted.id FROM UserRestriction r WHERE r.restrictor.id = :userId")
    List<Long> findRestrictedUserIdsByRestrictorId(@Param("userId") Long userId);

    /**
     * Find restrictions by type
     */
    List<UserRestriction> findByRestrictor_IdAndRestrictionType(Long restrictorId, String restrictionType);
}

