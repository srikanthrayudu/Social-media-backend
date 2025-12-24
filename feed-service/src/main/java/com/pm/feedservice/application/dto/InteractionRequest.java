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
public record InteractionRequest(
        @Schema(description = "User identifier", example = "u123") @NotBlank(message = "userId is required") String userId,

        @Schema(description = "Reel identifier", example = "r987") @NotBlank(message = "reelId is required") String reelId,

        @Schema(description = "Type of interaction", example = "LIKE") @NotNull(message = "type is required") InteractionType type,

        @Schema(description = "Optional numeric value (e.g., seconds watched)", example = "37") @Min(value = 0, message = "value must be >= 0") Long value,

        @Schema(description = "Client timestamp of the interaction", example = "2025-10-23T10:15:30Z") OffsetDateTime timestamp) {
    // For compatibility with code using getters if any (but prefer direct access)
    public String getUserId() {
        return userId();
    }

    public String getReelId() {
        return reelId();
    }

    public InteractionType getType() {
        return type();
    }

    public Long getValue() {
        return value();
    }

    public OffsetDateTime getTimestamp() {
        return timestamp();
    }
}
