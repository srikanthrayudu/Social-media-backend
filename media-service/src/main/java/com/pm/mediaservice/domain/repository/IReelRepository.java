package com.pm.mediaservice.domain.repository;

import com.pm.mediaservice.domain.model.ReelAggregate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Domain Repository interface for ReelAggregate
 * This is part of the domain layer and defines the contract
 */
public interface IReelRepository {

    ReelAggregate save(ReelAggregate reel);

    List<ReelAggregate> saveAll(Iterable<ReelAggregate> reels);

    Optional<ReelAggregate> findById(Long id);

    Page<ReelAggregate> findAll(Pageable pageable);

    Page<ReelAggregate> findByCategory(String category, Pageable pageable);

    Page<ReelAggregate> findByCreator(String creatorId, Pageable pageable);

    void deleteAll();
}

