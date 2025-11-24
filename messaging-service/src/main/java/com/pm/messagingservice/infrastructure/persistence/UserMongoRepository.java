package com.pm.messagingservice.infrastructure.persistence;

import com.pm.messagingservice.domain.user.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data MongoDB repository for User entity
 */
@Repository
public interface UserMongoRepository extends MongoRepository<User, String> {

    Optional<User> findByUserId(Long userId);

    Optional<User> findByUsername(String username);

    boolean existsByUserId(Long userId);

    void deleteByUserId(Long userId);
}

