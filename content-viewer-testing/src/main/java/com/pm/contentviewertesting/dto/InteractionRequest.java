package com.pm.contentviewertesting.dto;

import java.time.OffsetDateTime;

public class InteractionRequest {
    public String userId;
    public String reelId;
    public InteractionType type;
    public Long value;
    public OffsetDateTime timestamp;
}

