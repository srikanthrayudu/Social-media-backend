package com.pm.userservice.application.service;

import com.pm.userservice.domain.relationships.StoryHiddenFrom;
import com.pm.userservice.domain.relationships.UserBlock;
import com.pm.userservice.domain.relationships.UserRestriction;
import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.infrastructure.repository.StoryHiddenFromRepository;
import com.pm.userservice.infrastructure.repository.UserBlockRepository;
import com.pm.userservice.infrastructure.repository.UserRepository;
import com.pm.userservice.infrastructure.repository.UserRestrictionRepository;
import com.pm.userservice.infrastructure.webhook.WebhookEvent;
import com.pm.userservice.infrastructure.webhook.WebhookEventType;
import com.pm.userservice.infrastructure.webhook.WebhookService;
import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for managing user relationships using normalized tables.
 * Replaces JSON array storage with proper relational structure.
 * Notifies social-graph-service when block/restrict relationships change.
 */
@Service
@Observed(name = "user.relationships.service")
public class UserRelationshipService {

    private static final Logger log = LoggerFactory.getLogger(UserRelationshipService.class);

    private final UserBlockRepository userBlockRepository;
    private final UserRestrictionRepository userRestrictionRepository;
    private final StoryHiddenFromRepository storyHiddenFromRepository;
    private final UserRepository userRepository;
    private final WebhookService webhookService;

    public UserRelationshipService(UserBlockRepository userBlockRepository,
                                   UserRestrictionRepository userRestrictionRepository,
                                   StoryHiddenFromRepository storyHiddenFromRepository,
                                   UserRepository userRepository,
                                   WebhookService webhookService) {
        this.userBlockRepository = userBlockRepository;
        this.userRestrictionRepository = userRestrictionRepository;
        this.storyHiddenFromRepository = storyHiddenFromRepository;
        this.userRepository = userRepository;
        this.webhookService = webhookService;
    }

    // ==================== BLOCK OPERATIONS ====================

    @Transactional
    public UserBlock blockUser(Long blockerId, Long blockedId, String reason) {
        if (blockerId.equals(blockedId)) {
            throw new IllegalArgumentException("Cannot block yourself");
        }

        User blocker = userRepository.findById(blockerId)
                .orElseThrow(() -> new NotFoundException("Blocker user not found"));
        User blocked = userRepository.findById(blockedId)
                .orElseThrow(() -> new NotFoundException("User to block not found"));

        if (userBlockRepository.existsByBlocker_IdAndBlocked_Id(blockerId, blockedId)) {
            throw new IllegalStateException("User is already blocked");
        }

        UserBlock block = new UserBlock(blocker, blocked, reason);
        UserBlock saved = userBlockRepository.save(block);

        // Notify social-graph-service
        notifySocialGraphService(WebhookEventType.USER_BLOCKED, blockerId, blockedId, reason, null);

        return saved;
    }

    @Transactional
    public void unblockUser(Long blockerId, Long blockedId) {
        userBlockRepository.deleteByBlocker_IdAndBlocked_Id(blockerId, blockedId);

        // Notify social-graph-service
        notifySocialGraphService(WebhookEventType.USER_UNBLOCKED, blockerId, blockedId, null, null);
    }

    @Transactional(readOnly = true)
    public boolean isBlocked(Long blockerId, Long blockedId) {
        return userBlockRepository.existsByBlocker_IdAndBlocked_Id(blockerId, blockedId);
    }

    @Transactional(readOnly = true)
    public boolean isBlockedBidirectional(Long userId1, Long userId2) {
        return userBlockRepository.existsBidirectionalBlock(userId1, userId2);
    }

    @Transactional(readOnly = true)
    public Page<UserBlock> getBlockedUsers(Long userId, Pageable pageable) {
        return userBlockRepository.findByBlocker_Id(userId, pageable);
    }

    @Transactional(readOnly = true)
    public List<Long> getBlockedUserIds(Long userId) {
        return userBlockRepository.findBlockedUserIdsByBlockerId(userId);
    }

    // ==================== RESTRICTION OPERATIONS ====================

    @Transactional
    public UserRestriction restrictUser(Long restrictorId, Long restrictedId, String restrictionType, String reason) {
        if (restrictorId.equals(restrictedId)) {
            throw new IllegalArgumentException("Cannot restrict yourself");
        }

        User restrictor = userRepository.findById(restrictorId)
                .orElseThrow(() -> new NotFoundException("Restrictor user not found"));
        User restricted = userRepository.findById(restrictedId)
                .orElseThrow(() -> new NotFoundException("User to restrict not found"));

        if (userRestrictionRepository.existsByRestrictor_IdAndRestricted_Id(restrictorId, restrictedId)) {
            throw new IllegalStateException("User is already restricted");
        }

        UserRestriction restriction = new UserRestriction(restrictor, restricted,
                restrictionType != null ? restrictionType : "COMMENT_LIMIT", reason);
        UserRestriction saved = userRestrictionRepository.save(restriction);

        // Notify social-graph-service
        notifySocialGraphService(WebhookEventType.USER_RESTRICTED, restrictorId, restrictedId, reason, restrictionType);

        return saved;
    }

    @Transactional
    public void unrestrictUser(Long restrictorId, Long restrictedId) {
        userRestrictionRepository.deleteByRestrictor_IdAndRestricted_Id(restrictorId, restrictedId);

        // Notify social-graph-service
        notifySocialGraphService(WebhookEventType.USER_UNRESTRICTED, restrictorId, restrictedId, null, null);
    }

    @Transactional(readOnly = true)
    public boolean isRestricted(Long restrictorId, Long restrictedId) {
        return userRestrictionRepository.existsByRestrictor_IdAndRestricted_Id(restrictorId, restrictedId);
    }

    @Transactional(readOnly = true)
    public Page<UserRestriction> getRestrictedUsers(Long userId, Pageable pageable) {
        return userRestrictionRepository.findByRestrictor_Id(userId, pageable);
    }

    @Transactional(readOnly = true)
    public List<Long> getRestrictedUserIds(Long userId) {
        return userRestrictionRepository.findRestrictedUserIdsByRestrictorId(userId);
    }

    // ==================== STORY HIDDEN OPERATIONS ====================

    @Transactional
    public StoryHiddenFrom hideStoryFromUser(Long ownerId, Long hiddenUserId) {
        if (ownerId.equals(hiddenUserId)) {
            throw new IllegalArgumentException("Cannot hide stories from yourself");
        }

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new NotFoundException("Owner user not found"));
        User hiddenUser = userRepository.findById(hiddenUserId)
                .orElseThrow(() -> new NotFoundException("User to hide from not found"));

        if (storyHiddenFromRepository.existsByOwner_IdAndHiddenUser_Id(ownerId, hiddenUserId)) {
            throw new IllegalStateException("User is already hidden from stories");
        }

        StoryHiddenFrom hidden = new StoryHiddenFrom(owner, hiddenUser);
        return storyHiddenFromRepository.save(hidden);
    }

    @Transactional
    public void unhideStoryFromUser(Long ownerId, Long hiddenUserId) {
        storyHiddenFromRepository.deleteByOwner_IdAndHiddenUser_Id(ownerId, hiddenUserId);
    }

    @Transactional(readOnly = true)
    public boolean isHiddenFromStory(Long ownerId, Long viewerId) {
        return !storyHiddenFromRepository.canViewStories(ownerId, viewerId);
    }

    @Transactional(readOnly = true)
    public boolean canViewStories(Long ownerId, Long viewerId) {
        return storyHiddenFromRepository.canViewStories(ownerId, viewerId);
    }

    @Transactional(readOnly = true)
    public List<Long> getHiddenStoryUserIds(Long userId) {
        return storyHiddenFromRepository.findHiddenUserIdsByOwnerId(userId);
    }

    @Transactional(readOnly = true)
    public List<StoryHiddenFrom> getHiddenFromList(Long ownerId) {
        return storyHiddenFromRepository.findByOwner_Id(ownerId);
    }

    // ==================== WEBHOOK NOTIFICATIONS ====================

    /**
     * Notify social-graph-service about user relationship changes.
     * This ensures the social graph stays in sync with block/restrict changes.
     */
    private void notifySocialGraphService(WebhookEventType eventType, Long userId1, Long userId2,
                                          String reason, String restrictionType) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("blockerId", userId1);
            payload.put("blockedId", userId2);

            if (reason != null) {
                payload.put("reason", reason);
            }
            if (restrictionType != null) {
                payload.put("restrictionType", restrictionType);
            }

            WebhookEvent event = new WebhookEvent(
                eventType.getValue(),
                userId1,
                payload
            );

            webhookService.sendToSocialGraphService(event);
            log.debug("Notified social-graph-service of {} from user {} to user {}",
                eventType, userId1, userId2);
        } catch (Exception e) {
            // Log but don't fail the main operation - eventual consistency is acceptable
            log.error("Failed to notify social-graph-service of {}: {}", eventType, e.getMessage());
        }
    }
}

