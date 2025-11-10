package com.pm.mlmodelv2.presentation.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * API DTO for ranking response
 */
public class RankResponseDTO {
    @JsonProperty("ranked_reels")
    private List<ReelDTO> rankedReels;

    public RankResponseDTO() {
    }

    public RankResponseDTO(List<ReelDTO> rankedReels) {
        this.rankedReels = rankedReels;
    }

    public List<ReelDTO> getRankedReels() {
        return rankedReels;
    }

    public void setRankedReels(List<ReelDTO> rankedReels) {
        this.rankedReels = rankedReels;
    }
}


