package com.example.mlmodelv1.presentation.dto;

import java.util.List;

/**
 * DTO for category-wise batch ranking response.
 */
public record BatchRankResponseDTO(
        String category,
        List<ReelDTO> ranked_reels,
        int batch_number,
        int total_batches
) {
}
