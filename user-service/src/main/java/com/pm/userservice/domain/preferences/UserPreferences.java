
package com.pm.userservice.domain.preferences;

import com.pm.userservice.domain.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "user_preferences", indexes = {
        @Index(name = "idx_user_preferences_user", columnList = "user_id", unique = true)
})
public class UserPreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 10)
    private String language = "en";

    @Column(nullable = false)
    private boolean notificationsEnabled = true;

    @Column(length = 20)
    private String theme = "light";

    @Lob
    private String otherSettingsJson; // JSON string for extensible settings

    @Embedded
    private CategoryWeights categoryWeights = new CategoryWeights();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getOtherSettingsJson() { return otherSettingsJson; }
    public void setOtherSettingsJson(String otherSettingsJson) { this.otherSettingsJson = otherSettingsJson; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public CategoryWeights getCategoryWeights() { return categoryWeights; }
    public void setCategoryWeights(CategoryWeights categoryWeights) { this.categoryWeights = categoryWeights; }
}

