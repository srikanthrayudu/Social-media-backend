package com.pm.mediaservice.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Value Object representing creator information
 */
@Embeddable
public class CreatorInfo {

    @Column(nullable = false)
    private String creatorId;

    public CreatorInfo() {
    }

    public CreatorInfo(String creatorId) {
        this.creatorId = creatorId;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }
}

