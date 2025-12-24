package com.pm.mediaservice.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Value Object representing creator information
 * Uses userId for consistency with other services
 */
@Embeddable
public class CreatorInfo {

    @Column(name = "creator_id", nullable = false)
    private String userId;

    public CreatorInfo() {
    }

    public CreatorInfo(String userId) {
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    // Deprecated - use getUserId() instead
    @Deprecated
    public String getCreatorId() {
        return userId;
    }

    // Deprecated - use setUserId() instead
    @Deprecated
    public void setCreatorId(String userId) {
        this.userId = userId;
    }
}

