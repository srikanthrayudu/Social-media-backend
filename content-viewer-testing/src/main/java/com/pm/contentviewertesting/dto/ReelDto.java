package com.pm.contentviewertesting.dto;

public class ReelDto {
    public String id;
    public String title;
    public long views;
    public long likes;
    public long watchTime;
    public long shares;
    public String category;
    public double score;

    @Override
    public String toString() {
        return "ReelDto{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", score=" + score +
                '}';
    }
}

