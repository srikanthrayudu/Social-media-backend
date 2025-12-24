package com.pm.contentviewertesting.dto;

import java.time.OffsetDateTime;

public record InteractionRequest(
        String userId,
        String reelId,
        InteractionType type,
        Long value,
        OffsetDateTime timestamp
) {}
