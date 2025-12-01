package com.pm.mediaservice.infrastructure.persistence;

import com.pm.mediaservice.domain.model.PostAggregate;
import com.pm.mediaservice.domain.repository.IPostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PostRepositoryImpl implements IPostRepository {

    private final PostJpaRepository jpaRepository;

    public PostRepositoryImpl(PostJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public PostAggregate save(PostAggregate post) {
        return jpaRepository.save(post);
    }

    @Override
    public Optional<PostAggregate> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<PostAggregate> findAll(Pageable pageable) {
        return jpaRepository.findPublicPosts(pageable);
    }

    @Override
    public Page<PostAggregate> findByCreatorId(String creatorId, Pageable pageable) {
        return jpaRepository.findByCreatorInfo_CreatorId(creatorId, pageable);
    }

    @Override
    public Page<PostAggregate> findByVisibility(String visibility, Pageable pageable) {
        return jpaRepository.findByVisibility(visibility, pageable);
    }

    @Override
    public List<PostAggregate> findByHashtag(String hashtag) {
        return jpaRepository.findByHashtag(hashtag);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }
}

