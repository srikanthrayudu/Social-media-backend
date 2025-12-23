package com.example.socialgraphservice.presentation.dto;

import java.util.Set;

/**
 * Response DTO for mutual connections query
 */
public class MutualConnectionsResponse {

    private String userAId;
    private String userBId;
    private Set<String> mutualFollows;
    private Set<String> commonFollowers;
    private boolean areMutualFollowers;
    private int mutualFollowsCount;

    public MutualConnectionsResponse() {
    }

    public String getUserAId() {
        return userAId;
    }

    public void setUserAId(String userAId) {
        this.userAId = userAId;
    }

    public String getUserBId() {
        return userBId;
    }

    public void setUserBId(String userBId) {
        this.userBId = userBId;
    }

    public Set<String> getMutualFollows() {
        return mutualFollows;
    }

    public void setMutualFollows(Set<String> mutualFollows) {
        this.mutualFollows = mutualFollows;
    }

    public Set<String> getCommonFollowers() {
        return commonFollowers;
    }

    public void setCommonFollowers(Set<String> commonFollowers) {
        this.commonFollowers = commonFollowers;
    }

    public boolean isAreMutualFollowers() {
        return areMutualFollowers;
    }

    public void setAreMutualFollowers(boolean areMutualFollowers) {
        this.areMutualFollowers = areMutualFollowers;
    }

    public int getMutualFollowsCount() {
        return mutualFollowsCount;
    }

    public void setMutualFollowsCount(int mutualFollowsCount) {
        this.mutualFollowsCount = mutualFollowsCount;
    }
}

