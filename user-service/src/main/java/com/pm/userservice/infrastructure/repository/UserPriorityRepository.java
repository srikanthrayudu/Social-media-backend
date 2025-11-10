package com.pm.userservice.infrastructure.repository;

import com.pm.userservice.domain.priority.UserPriority;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserPriorityRepository extends JpaRepository<UserPriority, Long> {
    List<UserPriority> findByUser_Id(Long userId);
    void deleteByUser_Id(Long userId);
    Optional<UserPriority> findByUser_IdAndCategoryIgnoreCase(Long userId, String category);
}

