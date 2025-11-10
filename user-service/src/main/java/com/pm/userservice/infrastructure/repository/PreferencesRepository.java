package com.pm.userservice.infrastructure.repository;

import com.pm.userservice.domain.preferences.UserPreferences;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PreferencesRepository extends JpaRepository<UserPreferences, Long> {
    Optional<UserPreferences> findByUser_Id(Long userId);
    boolean existsByUser_Id(Long userId);
}

