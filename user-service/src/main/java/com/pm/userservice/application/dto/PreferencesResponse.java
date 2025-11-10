package com.pm.userservice.application.dto;

import java.time.Instant;
import java.util.Map;

public record PreferencesResponse(
        Long userId,
        String language,
        boolean notificationsEnabled,
        String theme,
        String otherSettingsJson,
        Map<String, Double> categoryWeights,
        Instant updatedAt
) {}

