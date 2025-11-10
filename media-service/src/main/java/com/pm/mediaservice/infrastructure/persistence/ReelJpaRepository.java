package com.pm.mediaservice.infrastructure.persistence;

import com.pm.mediaservice.domain.model.ReelAggregate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * JPA Repository interface - Infrastructure layer implementation
 */
public interface ReelJpaRepository extends JpaRepository<ReelAggregate, Long> {

    @Query("select distinct r from ReelAggregate r join r.metadata.categoryBoxes c where lower(c) = lower(:category)")
    Page<ReelAggregate> findByCategory(@Param("category") String category, Pageable pageable);

    @Query("select r from ReelAggregate r where r.creatorInfo.creatorId = :creatorId")
    Page<ReelAggregate> findByCreator(@Param("creatorId") String creatorId, Pageable pageable);
}

