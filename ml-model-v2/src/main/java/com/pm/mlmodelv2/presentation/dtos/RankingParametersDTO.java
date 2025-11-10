package com.pm.mlmodelv2.presentation.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * API DTO for ranking parameters
 */
public class RankingParametersDTO {
    @JsonProperty("wViews")
    private double wViews;

    @JsonProperty("wLikes")
    private double wLikes;

    @JsonProperty("wWatchTime")
    private double wWatchTime;

    @JsonProperty("wShares")
    private double wShares;

    public RankingParametersDTO() {
    }

    public RankingParametersDTO(double wViews, double wLikes, double wWatchTime, double wShares) {
        this.wViews = wViews;
        this.wLikes = wLikes;
        this.wWatchTime = wWatchTime;
        this.wShares = wShares;
    }

    public double getWViews() {
        return wViews;
    }

    public void setWViews(double wViews) {
        this.wViews = wViews;
    }

    public double getWLikes() {
        return wLikes;
    }

    public void setWLikes(double wLikes) {
        this.wLikes = wLikes;
    }

    public double getWWatchTime() {
        return wWatchTime;
    }

    public void setWWatchTime(double wWatchTime) {
        this.wWatchTime = wWatchTime;
    }

    public double getWShares() {
        return wShares;
    }

    public void setWShares(double wShares) {
        this.wShares = wShares;
    }
}


