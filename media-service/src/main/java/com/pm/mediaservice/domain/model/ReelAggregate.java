package com.pm.mediaservice.domain.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Reel Aggregate Root - Core domain entity representing a media reel.
 * Contains business logic and invariants.
 */
@Entity
@Table(name = "reels")
public class ReelAggregate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private CreatorInfo creatorInfo;

    @Embedded
    private MediaMetadata metadata;

    @Embedded
    private MediaUrls mediaUrls;

    @Embedded
    private InteractionStats stats;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProcessingStatus status;

    @Column(nullable = false, updatable = false)
    private Instant uploadTimestamp;

    // Constructors

    protected ReelAggregate() {
    }

    private ReelAggregate(Long id, CreatorInfo creatorInfo, MediaMetadata metadata,
                         MediaUrls mediaUrls, InteractionStats stats,
                         ProcessingStatus status, Instant uploadTimestamp) {
        this.id = id;
        this.creatorInfo = creatorInfo;
        this.metadata = metadata;
        this.mediaUrls = mediaUrls;
        this.stats = stats;
        this.status = status;
        this.uploadTimestamp = uploadTimestamp;
    }

    // Domain methods

    /**
     * Factory method to create a new reel during upload
     */
    public static ReelAggregate createNew(String creatorId, String title, String description,
                                          List<String> hashtags, List<String> tags,
                                          List<String> categoryBoxes, String language,
                                          String visibility, String location) {
        validateCreatorId(creatorId);
        validateTitle(title);

        MediaMetadata metadata = new MediaMetadata(
            title,
            description,
            "reel",
            hashtags != null ? new ArrayList<>(hashtags) : new ArrayList<>(),
            tags != null ? new ArrayList<>(tags) : new ArrayList<>(),
            categoryBoxes != null ? new ArrayList<>(categoryBoxes) : new ArrayList<>(),
            0L,
            "seconds",
            language,
            visibility,
            location
        );

        return new ReelAggregate(
            null,
            new CreatorInfo(creatorId),
            metadata,
            new MediaUrls(),
            new InteractionStats(),
            ProcessingStatus.UPLOADING,
            Instant.now()
        );
    }

    /**
     * Mark reel as ready with media URLs and duration
     */
    public void markAsReady(String mediaUrl, String thumbnailUrl, long durationSeconds) {
        if (this.status != ProcessingStatus.UPLOADING) {
            throw new IllegalStateException("Can only mark UPLOADING reels as READY");
        }
        this.mediaUrls = new MediaUrls(mediaUrl, thumbnailUrl);
        this.metadata.setDuration(durationSeconds);
        this.status = ProcessingStatus.READY;
    }

    /**
     * Mark reel as failed
     */
    public void markAsFailed() {
        this.status = ProcessingStatus.FAILED;
    }

    /**
     * Record a view interaction
     */
    public void recordView() {
        this.stats.incrementViews();
    }

    /**
     * Record a like interaction
     */
    public void recordLike() {
        this.stats.incrementLikes();
    }

    /**
     * Record a share interaction
     */
    public void recordShare() {
        this.stats.incrementShares();
    }

    /**
     * Update the score (used by ranking algorithms)
     */
    public void updateScore(double newScore) {
        this.stats.setScore(newScore);
    }

    // Business validation methods

    private static void validateCreatorId(String creatorId) {
        if (creatorId == null || creatorId.isBlank()) {
            throw new IllegalArgumentException("Creator ID is required");
        }
    }

    private static void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
    }


    public Long getId() {
        return id;
    }

    public String getCreatorId() {
        return creatorInfo != null ? creatorInfo.getCreatorId() : null;
    }

    public String getTitle() {
        return metadata != null ? metadata.getTitle() : null;
    }

    public String getDescription() {
        return metadata != null ? metadata.getDescription() : null;
    }

    public String getType() {
        return metadata != null ? metadata.getType() : null;
    }

    public List<String> getHashtags() {
        return metadata != null ? metadata.getHashtags() : new ArrayList<>();
    }

    public List<String> getTags() {
        return metadata != null ? metadata.getTags() : new ArrayList<>();
    }

    public List<String> getCategoryBoxes() {
        return metadata != null ? metadata.getCategoryBoxes() : new ArrayList<>();
    }

    public long getDuration() {
        return metadata != null ? metadata.getDuration() : 0L;
    }

    public String getDurationUnit() {
        return metadata != null ? metadata.getDurationUnit() : "seconds";
    }

    public String getLanguage() {
        return metadata != null ? metadata.getLanguage() : null;
    }

    public String getVisibility() {
        return metadata != null ? metadata.getVisibility() : "PUBLIC";
    }

    public String getLocation() {
        return metadata != null ? metadata.getLocation() : null;
    }

    public String getMediaUrl() {
        return mediaUrls != null ? mediaUrls.getMediaUrl() : null;
    }

    public String getThumbnailUrl() {
        return mediaUrls != null ? mediaUrls.getThumbnailUrl() : null;
    }

    public long getViews() {
        return stats != null ? stats.getViews() : 0L;
    }

    public long getLikes() {
        return stats != null ? stats.getLikes() : 0L;
    }

    public long getShares() {
        return stats != null ? stats.getShares() : 0L;
    }

    public double getScore() {
        return stats != null ? stats.getScore() : 0.0;
    }

    public ProcessingStatus getStatus() {
        return status;
    }

    public Instant getUploadTimestamp() {
        return uploadTimestamp;
    }
}

