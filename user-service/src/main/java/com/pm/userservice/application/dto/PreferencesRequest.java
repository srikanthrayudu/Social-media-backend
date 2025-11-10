package com.pm.userservice.application.dto;

import java.util.Map;

public record PreferencesRequest(
    String language,
    Boolean notificationsEnabled,
    String theme,
    String otherSettingsJson,
    Map<String, Double> categoryWeights,
    Boolean replace
) {}

