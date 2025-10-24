package com.pm.userservice.application.service;

import com.pm.userservice.application.dto.UserDtos;
import com.pm.userservice.domain.priority.UserPriority;
import com.pm.userservice.domain.user.User;
import com.pm.userservice.infrastructure.exception.NotFoundException;
import com.pm.userservice.infrastructure.repository.UserPriorityRepository;
import com.pm.userservice.infrastructure.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PriorityService {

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

        // Delete all existing priorities for this user
        priorityRepository.deleteByUser_Id(userId);

        // Create new priorities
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
}

