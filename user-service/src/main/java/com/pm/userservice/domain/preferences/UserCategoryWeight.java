package com.pm.userservice.domain.preferences;

import com.pm.userservice.domain.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Normalized entity for user category weights.
 * Replaces JSONB storage for better querying and indexing (1NF compliant).
 * Weights are stored as percentages (0-100) and must sum to 100 for each user.
 */
@Entity
@Table(name = "user_category_weights",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "category_code"}),
    indexes = {
        @Index(name = "idx_user_category_weights_user", columnList = "user_id"),
        @Index(name = "idx_user_category_weights_category", columnList = "category_code"),
        @Index(name = "idx_user_category_weights_weight", columnList = "weight")
    })
public class UserCategoryWeight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "category_code", nullable = false, length = 50)
    private String categoryCode;

    /**
     * Weight as percentage (0-100). All weights for a user should sum to 100.
     */
    @Column(nullable = false, precision = 7, scale = 4)
    private BigDecimal weight = BigDecimal.valueOf(6.6667); // Default: 100/15 categories

    @Column(name = "interaction_count")
    private Long interactionCount = 0L;

    @Column(name = "last_interaction_at")
    private Instant lastInteractionAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserCategoryWeight() {}

    public UserCategoryWeight(User user, String categoryCode, BigDecimal weight) {
        this.user = user;
        this.categoryCode = categoryCode;
        this.weight = weight;
    }

    public UserCategoryWeight(User user, String categoryCode, double weight) {
        this.user = user;
        this.categoryCode = categoryCode;
        this.weight = BigDecimal.valueOf(weight);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public void setWeight(double weight) {
        this.weight = BigDecimal.valueOf(weight);
    }

    public Long getInteractionCount() {
        return interactionCount;
    }

    public void setInteractionCount(Long interactionCount) {
        this.interactionCount = interactionCount;
    }

    public void incrementInteractionCount() {
        this.interactionCount = (this.interactionCount == null ? 0L : this.interactionCount) + 1;
        this.lastInteractionAt = Instant.now();
    }

    public Instant getLastInteractionAt() {
        return lastInteractionAt;
    }

    public void setLastInteractionAt(Instant lastInteractionAt) {
        this.lastInteractionAt = lastInteractionAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public double getWeightAsDouble() {
        return weight != null ? weight.doubleValue() : 0.0;
    }
}

