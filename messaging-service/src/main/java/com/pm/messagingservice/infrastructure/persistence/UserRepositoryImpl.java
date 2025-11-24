package com.pm.messagingservice.infrastructure.persistence;

import com.pm.messagingservice.domain.user.User;
import com.pm.messagingservice.domain.user.UserRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Implementation of UserRepository using MongoDB
 */
@Repository
@Primary
public class UserRepositoryImpl implements UserRepository {

    private final UserMongoRepository mongoRepository;

    public UserRepositoryImpl(UserMongoRepository mongoRepository) {
        this.mongoRepository = mongoRepository;
    }

    @Override
    public User save(User user) {
        return mongoRepository.save(user);
    }

    @Override
    public Optional<User> findByUserId(Long userId) {
        return mongoRepository.findByUserId(userId);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return mongoRepository.findByUsername(username);
    }

    @Override
    public boolean existsByUserId(Long userId) {
        return mongoRepository.existsByUserId(userId);
    }

    @Override
    public void deleteByUserId(Long userId) {
        mongoRepository.deleteByUserId(userId);
    }
}

