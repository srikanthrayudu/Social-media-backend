package com.example.socialgraphservice.presentation.dto;

import java.util.List;
import java.util.Set;

/**
 * Response DTO for user connections
 *
 * PRESENTATION LAYER:
 * - Aggregates multiple domain queries into a single response
 * - Converts domain types (UserId) to primitive types (String)
 */
public class UserConnectionsResponse {

    private String userId;
    private Set<String> following;
    private Set<String> followers;
    private Set<String> blockedUsers;
    private Set<String> trustedUsers;
    private List<String> suggestedConnections;

    public UserConnectionsResponse() {
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Set<String> getFollowing() {
        return following;
    }

    public void setFollowing(Set<String> following) {
        this.following = following;
    }

    public Set<String> getFollowers() {
        return followers;
    }

    public void setFollowers(Set<String> followers) {
        this.followers = followers;
    }

    public Set<String> getBlockedUsers() {
        return blockedUsers;
    }

    public void setBlockedUsers(Set<String> blockedUsers) {
        this.blockedUsers = blockedUsers;
    }

    public Set<String> getTrustedUsers() {
        return trustedUsers;
    }

    public void setTrustedUsers(Set<String> trustedUsers) {
        this.trustedUsers = trustedUsers;
    }

    public List<String> getSuggestedConnections() {
        return suggestedConnections;
    }

    public void setSuggestedConnections(List<String> suggestedConnections) {
        this.suggestedConnections = suggestedConnections;
    }
}

