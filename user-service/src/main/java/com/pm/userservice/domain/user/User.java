package com.pm.userservice.domain.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @Email
    @NotBlank
    @Column(unique = true)
    private String email;

    @NotBlank
    @Column(unique = true)
    private String username;

    private String avatarUrl;

    private String bio;

    private String pronouns;

    @Column(name = "website_link")
    private String websiteLink;

    @Column(name = "display_name")
    private String displayName;

    private String gender;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_story_highlights", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "highlight")
    private List<String> storyHighlights = new ArrayList<>();

    @Column(name = "posts_count")
    private Long postsCount = 0L;

    @Column(name = "reels_count")
    private Long reelsCount = 0L;

    @Column(name = "max_posts_quota")
    private Long maxPostsQuota = 2000L;

    @Column(name = "max_reels_quota")
    private Long maxReelsQuota = 2000L;

    @Column(name = "followers_count")
    private Long followersCount = 0L;

    @Column(name = "following_count")
    private Long followingCount = 0L;

    @Column(name = "demo_user", nullable = false, columnDefinition = "boolean default false")
    private Boolean demoUser = Boolean.FALSE;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getPronouns() {
        return pronouns;
    }

    public void setPronouns(String pronouns) {
        this.pronouns = pronouns;
    }

    public String getWebsiteLink() {
        return websiteLink;
    }

    public void setWebsiteLink(String websiteLink) {
        this.websiteLink = websiteLink;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public List<String> getStoryHighlights() {
        return storyHighlights;
    }

    public void setStoryHighlights(List<String> storyHighlights) {
        this.storyHighlights = storyHighlights;
    }

    public Long getPostsCount() {
        return postsCount;
    }

    public void setPostsCount(Long postsCount) {
        this.postsCount = postsCount;
    }

    public Long getReelsCount() {
        return reelsCount;
    }

    public void setReelsCount(Long reelsCount) {
        this.reelsCount = reelsCount;
    }

    public Long getMaxPostsQuota() {
        return maxPostsQuota;
    }

    public void setMaxPostsQuota(Long maxPostsQuota) {
        this.maxPostsQuota = maxPostsQuota;
    }

    public Long getMaxReelsQuota() {
        return maxReelsQuota;
    }

    public void setMaxReelsQuota(Long maxReelsQuota) {
        this.maxReelsQuota = maxReelsQuota;
    }

    public Long getFollowersCount() {
        return followersCount;
    }

    public void setFollowersCount(Long followersCount) {
        this.followersCount = followersCount;
    }

    public Long getFollowingCount() {
        return followingCount;
    }

    public void setFollowingCount(Long followingCount) {
        this.followingCount = followingCount;
    }

    public boolean isDemoUser() {
        return Boolean.TRUE.equals(demoUser);
    }

    public void setDemoUser(boolean demoUser) {
        this.demoUser = demoUser;
    }

    public Boolean getDemoUser() {
        return demoUser;
    }

    public void setDemoUser(Boolean demoUser) {
        this.demoUser = (demoUser != null ? demoUser : Boolean.FALSE);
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
}
