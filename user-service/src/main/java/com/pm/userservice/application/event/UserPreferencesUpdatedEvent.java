package com.pm.userservice.application.event;

import com.pm.userservice.application.dto.PreferencesResponse;

public record UserPreferencesUpdatedEvent(Long userId, PreferencesResponse preferences) {}

