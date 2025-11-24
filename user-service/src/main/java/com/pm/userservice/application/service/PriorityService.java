package com.pm.userservice.application.service;

import com.pm.userservice.application.dto.UserDtos;
import com.pm.userservice.domain.priority.UserPriority;
import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.infrastructure.repository.UserPriorityRepository;
import com.pm.userservice.infrastructure.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PriorityService {

    private static final Logger log = LoggerFactory.getLogger(PriorityService.class);

    /**
     * All 15 platform categories - must match CategoryWeights
     */
    private static final String[] DEFAULT_CATEGORIES = {
        "Photography", "Technology", "Travel", "Food", "Fashion",
        "Gaming", "Sports", "Health", "Education", "ArtAndDesign",
        "Business", "Music", "Science", "Politics", "Lifestyle"
    };

    /**
     * Equal weight for each category (1.0 / 15 = ~0.0667)
     */
    private static final double EQUAL_WEIGHT = 1.0 / DEFAULT_CATEGORIES.length;

    private final UserPriorityRepository priorityRepository;
    private final UserRepository userRepository;

    public PriorityService(UserPriorityRepository priorityRepository, UserRepository userRepository) {
        this.priorityRepository = priorityRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserDtos.PriorityResponse get(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        List<UserPriority> priorities = priorityRepository.findByUser_Id(userId);
        List<UserDtos.PriorityItem> items = priorities.stream()
                .map(p -> new UserDtos.PriorityItem(p.getCategory(), p.getWeight(), p.getLastUpdated()))
                .collect(Collectors.toList());

        return new UserDtos.PriorityResponse(userId, items);
    }

    @Transactional
    public UserDtos.PriorityResponse put(Long userId, UserDtos.UpdatePriorityRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        priorityRepository.deleteByUser_Id(userId);

        if (req.priorities != null) {
            for (UserDtos.PriorityUpsertItem item : req.priorities) {
                UserPriority priority = new UserPriority();
                priority.setUser(user);
                priority.setCategory(item.category);
                priority.setWeight(item.weight);
                priorityRepository.save(priority);
            }
        }

        return get(userId);
    }

    /**
     * Initialize default priorities for a new user with 15 equal categories
     * This is called during user registration to populate user_priority table
     *
     * @param userId The user ID
     */
    @Transactional
    public void initializeDefaultPriorities(Long userId) {
        try {
            // Check if user exists
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new NotFoundException("User not found"));

            // Check if priorities already exist
            List<UserPriority> existingPriorities = priorityRepository.findByUser_Id(userId);
            if (!existingPriorities.isEmpty()) {
                log.debug("User {} already has {} priority entries, skipping initialization",
                         userId, existingPriorities.size());
                return;
            }

            // Create 15 equal priority entries
            log.debug("Initializing {} default priority categories for user {}",
                     DEFAULT_CATEGORIES.length, userId);

            for (String category : DEFAULT_CATEGORIES) {
                UserPriority priority = new UserPriority();
                priority.setUser(user);
                priority.setCategory(category);
                priority.setWeight(EQUAL_WEIGHT);
                priorityRepository.save(priority);
            }

            log.info("✅ Initialized {} priority categories for user {}",
                    DEFAULT_CATEGORIES.length, userId);

        } catch (NotFoundException e) {
            log.error("❌ Cannot initialize priorities: User {} not found", userId);
            throw e;
        } catch (Exception e) {
            log.error("❌ Error initializing priorities for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to initialize user priorities", e);
        }
    }
}

