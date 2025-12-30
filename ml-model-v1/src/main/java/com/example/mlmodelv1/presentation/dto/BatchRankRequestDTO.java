package com.example.mlmodelv1.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO for category-wise batch ranking request.
 */
public record BatchRankRequestDTO(
        @NotBlank(message = "Category is required")
        String category,

        @NotEmpty(message = "Reels list cannot be empty")
        @Valid
        List<ReelDTO> reels,

        @NotNull(message = "Box parameters are required")
        @Valid
        RankingParametersDTO boxParams,

        @Min(value = 1, message = "Batch number must be at least 1")
        int batchNumber,

        @Min(value = 1, message = "Total batches must be at least 1")
        int totalBatches
) {
}
