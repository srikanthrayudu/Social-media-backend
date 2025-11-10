package com.pm.mediaservice.infrastructure.persistence;

import com.pm.mediaservice.domain.model.ReelAggregate;
import com.pm.mediaservice.domain.repository.IReelRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository adapter - implements domain repository interface using JPA
 */
@Repository
public class ReelRepositoryImpl implements IReelRepository {

    private final ReelJpaRepository jpaRepository;

    public ReelRepositoryImpl(ReelJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ReelAggregate save(ReelAggregate reel) {
        return jpaRepository.save(reel);
    }

    @Override
    public List<ReelAggregate> saveAll(Iterable<ReelAggregate> reels) {
        return jpaRepository.saveAll(reels);
    }

    @Override
    public Optional<ReelAggregate> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<ReelAggregate> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public Page<ReelAggregate> findByCategory(String category, Pageable pageable) {
        return jpaRepository.findByCategory(category, pageable);
    }

    @Override
    public Page<ReelAggregate> findByCreator(String creatorId, Pageable pageable) {
        return jpaRepository.findByCreator(creatorId, pageable);
    }

    @Override
    public void deleteAll() {
        jpaRepository.deleteAll();
    }
}

