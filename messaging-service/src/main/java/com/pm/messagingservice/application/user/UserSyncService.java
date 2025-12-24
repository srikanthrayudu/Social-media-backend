package com.pm.messagingservice.application.user;

import com.pm.messagingservice.domain.user.User;
import com.pm.messagingservice.domain.user.UserRepository;
import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Observed(name = "user.sync.service")
public class UserSyncService {
    private static final Logger log = LoggerFactory.getLogger(UserSyncService.class);
    private final UserRepository userRepository;

    public UserSyncService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public void syncUser(Long userId, String username, String email, String name, String action) {
        log.info("Syncing user: userId={}, username={}, action={}", userId, username, action);

        Optional<User> existingUser = userRepository.findByUserId(userId);

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.updateInfo(username, name, email);
            userRepository.save(user);
            log.info("Updated existing user: {}", userId);
        } else {
            User newUser = User.create(userId, username, email, name);
            userRepository.save(newUser);
            log.info("Created new user: {}", userId);
        }
    }
}

