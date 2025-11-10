package com.pm.mlmodelv2.presentation.dtos;

import java.util.List;

/**
 * API DTO for ranking request
 */
public class RankRequestDTO {
    private List<ReelDTO> reels;
    private RankingParametersDTO boxParams;

    public RankRequestDTO() {
    }

    public RankRequestDTO(List<ReelDTO> reels, RankingParametersDTO boxParams) {
        this.reels = reels;
        this.boxParams = boxParams;
    }

    public List<ReelDTO> getReels() {
        return reels;
    }

    public void setReels(List<ReelDTO> reels) {
        this.reels = reels;
    }

    public RankingParametersDTO getBoxParams() {
        return boxParams;
    }

    public void setBoxParams(RankingParametersDTO boxParams) {
        this.boxParams = boxParams;
    }
}


