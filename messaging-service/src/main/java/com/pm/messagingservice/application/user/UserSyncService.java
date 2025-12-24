package com.pm.messagingservice.application.user;

import com.pm.messagingservice.domain.user.User;
import com.pm.messagingservice.domain.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service to sync minimal user data (userId + username + avatarUrl) from user-service
 * Only stores what's needed for message display
 */
@Service
public class UserSyncService {
    private static final Logger log = LoggerFactory.getLogger(UserSyncService.class);
    private final UserRepository userRepository;

    public UserSyncService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public void syncUser(Long userId, String username, String avatarUrl) {
        log.info("Syncing user: userId={}, username={}, avatarUrl={}", userId, username, avatarUrl);

        Optional<User> existingUser = userRepository.findByUserId(userId);

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.updateProfile(username, avatarUrl);
            userRepository.save(user);
            log.info("✅ Updated profile for user: {}", userId);
        } else {
            User newUser = User.create(userId, username, avatarUrl);
            userRepository.save(newUser);
            log.info("✅ Created new user cache: userId={}, username={}, avatarUrl={}", userId, username, avatarUrl);
        }
    }
}

