package com.pm.userservice.domain.relationships;

import com.pm.userservice.domain.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/**
 * Entity representing users hidden from story visibility.
 * Normalized table replacing JSON array storage.
 */
@Entity
@Table(name = "story_hidden_from",
    uniqueConstraints = @UniqueConstraint(columnNames = {"owner_user_id", "hidden_user_id"}),
    indexes = {
        @Index(name = "idx_story_hidden_owner", columnList = "owner_user_id"),
        @Index(name = "idx_story_hidden_user", columnList = "hidden_user_id")
    })
public class StoryHiddenFrom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hidden_user_id", nullable = false)
    private User hiddenUser;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public StoryHiddenFrom() {}

    public StoryHiddenFrom(User owner, User hiddenUser) {
        this.owner = owner;
        this.hiddenUser = hiddenUser;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public User getHiddenUser() {
        return hiddenUser;
    }

    public void setHiddenUser(User hiddenUser) {
        this.hiddenUser = hiddenUser;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

