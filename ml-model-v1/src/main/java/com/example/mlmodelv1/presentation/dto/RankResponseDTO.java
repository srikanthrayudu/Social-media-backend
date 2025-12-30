package com.example.mlmodelv1.presentation.dto;

import java.util.List;

/**
 * API DTO for ranking response.
 */
public record RankResponseDTO(List<ReelDTO> ranked_reels) {
}
