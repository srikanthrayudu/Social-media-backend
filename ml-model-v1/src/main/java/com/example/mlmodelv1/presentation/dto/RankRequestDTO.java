package com.example.mlmodelv1.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * API DTO for ranking request.
 */
public record RankRequestDTO(
        @NotEmpty(message = "Reels list cannot be empty")
        @Valid
        List<ReelDTO> reels,

        @NotNull(message = "Box parameters are required")
        @Valid
        RankingParametersDTO boxParams
) {
}
