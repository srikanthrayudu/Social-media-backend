package com.pm.userservice.domain.relationships;

import com.pm.userservice.domain.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/**
 * Entity representing a user restricting another user.
 * Restricted users can still see content but their interactions are limited.
 * Normalized table replacing JSON array storage.
 */
@Entity
@Table(name = "user_restrictions",
    uniqueConstraints = @UniqueConstraint(columnNames = {"restrictor_user_id", "restricted_user_id"}),
    indexes = {
        @Index(name = "idx_user_restrictions_restrictor", columnList = "restrictor_user_id"),
        @Index(name = "idx_user_restrictions_restricted", columnList = "restricted_user_id")
    })
public class UserRestriction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restrictor_user_id", nullable = false)
    private User restrictor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restricted_user_id", nullable = false)
    private User restricted;

    @Column(name = "restriction_type", length = 50)
    private String restrictionType = "COMMENT_LIMIT";

    @Column(length = 500)
    private String reason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public UserRestriction() {}

    public UserRestriction(User restrictor, User restricted) {
        this.restrictor = restrictor;
        this.restricted = restricted;
    }

    public UserRestriction(User restrictor, User restricted, String restrictionType, String reason) {
        this.restrictor = restrictor;
        this.restricted = restricted;
        this.restrictionType = restrictionType;
        this.reason = reason;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getRestrictor() {
        return restrictor;
    }

    public void setRestrictor(User restrictor) {
        this.restrictor = restrictor;
    }

    public User getRestricted() {
        return restricted;
    }

    public void setRestricted(User restricted) {
        this.restricted = restricted;
    }

    public String getRestrictionType() {
        return restrictionType;
    }

    public void setRestrictionType(String restrictionType) {
        this.restrictionType = restrictionType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

