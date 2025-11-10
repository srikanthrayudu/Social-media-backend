package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.interaction.InteractionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

/**
 * Request body to record a user interaction with a reel.
 */
public class InteractionRequest {

    @Schema(description = "User identifier", example = "u123")
    @NotBlank(message = "userId is required")
    private String userId;

    @Schema(description = "Reel identifier", example = "r987")
    @NotBlank(message = "reelId is required")
    private String reelId;

    @Schema(description = "Type of interaction", example = "LIKE")
    @NotNull(message = "type is required")
    private InteractionType type;

    @Schema(description = "Optional numeric value (e.g., seconds watched)", example = "37")
    @Min(value = 0, message = "value must be >= 0")
    private Long value;

    @Schema(description = "Client timestamp of the interaction", example = "2025-10-23T10:15:30Z")
    private OffsetDateTime timestamp;

    public InteractionRequest() {}

    public InteractionRequest(String userId, String reelId, InteractionType type, Long value, OffsetDateTime timestamp) {
        this.userId = userId;
        this.reelId = reelId;
        this.type = type;
        this.value = value;
        this.timestamp = timestamp;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getReelId() { return reelId; }
    public void setReelId(String reelId) { this.reelId = reelId; }

    public InteractionType getType() { return type; }
    public void setType(InteractionType type) { this.type = type; }

    public Long getValue() { return value; }
    public void setValue(Long value) { this.value = value; }

    public OffsetDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(OffsetDateTime timestamp) { this.timestamp = timestamp; }
}

