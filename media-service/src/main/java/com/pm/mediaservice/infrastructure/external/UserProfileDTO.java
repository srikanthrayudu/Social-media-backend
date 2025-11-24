package com.pm.mediaservice.infrastructure.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * User Profile DTO from user-service
 * Used for creator validation and enrichment
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfileDTO {
    private String id;
    private String username;
    private String name;
    private String profilePictureUrl;
    private String bio;
    private boolean verified;
    private boolean active;

    // Constructors
    public UserProfileDTO() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String url) {
        this.profilePictureUrl = url;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

