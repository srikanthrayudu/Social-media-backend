package com.pm.mediaservice.domain.repository;

import com.pm.mediaservice.domain.model.PostAggregate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Domain repository interface for Post aggregate
 */
public interface IPostRepository {
    PostAggregate save(PostAggregate post);
    Optional<PostAggregate> findById(Long id);
    Page<PostAggregate> findAll(Pageable pageable);
    Page<PostAggregate> findByCreatorId(String creatorId, Pageable pageable);
    Page<PostAggregate> findByVisibility(String visibility, Pageable pageable);
    List<PostAggregate> findByHashtag(String hashtag);
    void deleteById(Long id);
    boolean existsById(Long id);
}

