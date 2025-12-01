package com.pm.messagingservice.infrastructure.external;

import com.pm.messagingservice.domain.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * LOCAL_ONLY participant validation.
 *
 * Validates user existence using the messaging-service MongoDB user read-model
 * populated via auth-service webhooks.
 */
@Component
public class LocalOnlyParticipantDirectory implements ParticipantDirectory {

    private static final Logger log = LoggerFactory.getLogger(LocalOnlyParticipantDirectory.class);

    private final UserRepository userRepository;

    public LocalOnlyParticipantDirectory(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<String> validateUsers(List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }

        return userIds.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(id -> !userExists(id))
                .collect(Collectors.toList());
    }

    @Override
    public boolean userExists(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return false;
        }

        try {
            Long id = Long.parseLong(userId.trim());
            return userRepository.existsByUserId(id);
        } catch (NumberFormatException e) {
            // Auth IDs are numeric in this system. If not numeric, it's definitely invalid.
            log.debug("Non-numeric user id received for participant validation: {}", userId);
            return false;
        }
    }
}

