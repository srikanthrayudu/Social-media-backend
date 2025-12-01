package com.pm.mediaservice.infrastructure.persistence;

import com.pm.mediaservice.domain.model.PostAggregate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostJpaRepository extends JpaRepository<PostAggregate, Long> {
    Page<PostAggregate> findByCreatorInfo_CreatorId(String creatorId, Pageable pageable);
    Page<PostAggregate> findByVisibility(String visibility, Pageable pageable);

    @Query("SELECT p FROM PostAggregate p JOIN p.hashtags h WHERE h = :hashtag")
    List<PostAggregate> findByHashtag(@Param("hashtag") String hashtag);

    @Query("SELECT p FROM PostAggregate p WHERE p.status = 'READY' AND p.visibility = 'PUBLIC' ORDER BY p.createdAt DESC")
    Page<PostAggregate> findPublicPosts(Pageable pageable);
}

