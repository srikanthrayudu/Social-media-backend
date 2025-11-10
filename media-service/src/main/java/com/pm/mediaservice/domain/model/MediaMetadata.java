package com.pm.mediaservice.domain.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Value Object representing media metadata
 */
@Embeddable
public class MediaMetadata {

    @Column(nullable = false)
    private String title;

    @Column(length = 4000)
    private String description;

    private String type;

    @ElementCollection
    @CollectionTable(name = "reel_hashtags", joinColumns = @JoinColumn(name = "reel_id"))
    @Column(name = "hashtag")
    private List<String> hashtags = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "reel_tags", joinColumns = @JoinColumn(name = "reel_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "reel_category_boxes", joinColumns = @JoinColumn(name = "reel_id"))
    @Column(name = "category")
    private List<String> categoryBoxes = new ArrayList<>();

    private long duration;

    private String durationUnit = "seconds";

    private String language;

    private String visibility = "PUBLIC";

    private String location;

    public MediaMetadata() {
    }

    public MediaMetadata(String title, String description, String type, List<String> hashtags,
                         List<String> tags, List<String> categoryBoxes, long duration, String durationUnit,
                         String language, String visibility, String location) {
        this.title = title;
        this.description = description;
        this.type = type;
        this.hashtags = hashtags != null ? hashtags : new ArrayList<>();
        this.tags = tags != null ? tags : new ArrayList<>();
        this.categoryBoxes = categoryBoxes != null ? categoryBoxes : new ArrayList<>();
        this.duration = duration;
        this.durationUnit = durationUnit;
        this.language = language;
        this.visibility = visibility != null ? visibility : "PUBLIC";
        this.location = location;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getHashtags() {
        return hashtags;
    }

    public void setHashtags(List<String> hashtags) {
        this.hashtags = hashtags;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<String> getCategoryBoxes() {
        return categoryBoxes;
    }

    public void setCategoryBoxes(List<String> categoryBoxes) {
        this.categoryBoxes = categoryBoxes;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public String getDurationUnit() {
        return durationUnit;
    }

    public void setDurationUnit(String durationUnit) {
        this.durationUnit = durationUnit;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}

