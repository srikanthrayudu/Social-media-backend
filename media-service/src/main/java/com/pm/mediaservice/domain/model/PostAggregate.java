package com.pm.mediaservice.domain.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Post Aggregate Root - Core domain entity representing a social media post.
 * Supports text, images, and mixed media content.
 */
@Entity
@Table(name = "posts")
public class PostAggregate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private CreatorInfo creatorInfo;

    @Column(nullable = false)
    private String title;

    @Column(length = 10000)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PostType postType; // TEXT_ONLY, IMAGE, IMAGES, MIXED

    @ElementCollection
    @CollectionTable(name = "post_images", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "image_url")
    private List<String> imageUrls = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "post_hashtags", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "hashtag")
    private List<String> hashtags = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "post_tags", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "post_categories", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "category")
    private List<String> categories = new ArrayList<>();

    @Embedded
    private InteractionStats stats;

    @Column(nullable = false)
    private String visibility = "PUBLIC"; // PUBLIC, PRIVATE, FOLLOWERS_ONLY

    private String language;
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProcessingStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    // Constructors
    protected PostAggregate() {
    }

    private PostAggregate(Long id, CreatorInfo creatorInfo, String title, String content,
                         PostType postType, List<String> imageUrls, List<String> hashtags,
                         List<String> tags, List<String> categories, InteractionStats stats,
                         String visibility, String language, String location,
                         ProcessingStatus status, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.creatorInfo = creatorInfo;
        this.title = title;
        this.content = content;
        this.postType = postType;
        this.imageUrls = imageUrls != null ? imageUrls : new ArrayList<>();
        this.hashtags = hashtags != null ? hashtags : new ArrayList<>();
        this.tags = tags != null ? tags : new ArrayList<>();
        this.categories = categories != null ? categories : new ArrayList<>();
        this.stats = stats != null ? stats : new InteractionStats();
        this.visibility = visibility != null ? visibility : "PUBLIC";
        this.language = language;
        this.location = location;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Factory methods

    /**
     * Create a text-only post
     */
    public static PostAggregate createTextPost(String creatorId, String title, String content,
                                               List<String> hashtags, List<String> tags,
                                               List<String> categories, String language,
                                               String visibility, String location) {
        validateCreatorId(creatorId);
        validateContent(content);

        Instant now = Instant.now();
        return new PostAggregate(
            null,
            new CreatorInfo(creatorId),
            title,
            content,
            PostType.TEXT_ONLY,
            new ArrayList<>(),
            hashtags,
            tags,
            categories,
            new InteractionStats(),
            visibility,
            language,
            location,
            ProcessingStatus.READY, // Text posts are immediately ready
            now,
            now
        );
    }

    /**
     * Create a post with images (processing required)
     */
    public static PostAggregate createImagePost(String creatorId, String title, String content,
                                                List<String> hashtags, List<String> tags,
                                                List<String> categories, String language,
                                                String visibility, String location) {
        validateCreatorId(creatorId);

        Instant now = Instant.now();
        return new PostAggregate(
            null,
            new CreatorInfo(creatorId),
            title,
            content,
            PostType.IMAGE,
            new ArrayList<>(),
            hashtags,
            tags,
            categories,
            new InteractionStats(),
            visibility,
            language,
            location,
            ProcessingStatus.UPLOADING, // Images need processing
            now,
            now
        );
    }

    // Domain methods

    /**
     * Add image URL to the post
     */
    public void addImageUrl(String imageUrl) {
        if (imageUrl != null && !imageUrl.isBlank()) {
            this.imageUrls.add(imageUrl);
            // Update post type based on image count
            if (this.imageUrls.size() > 1) {
                this.postType = PostType.IMAGES;
            } else if (this.content != null && !this.content.isBlank()) {
                this.postType = PostType.MIXED;
            } else {
                this.postType = PostType.IMAGE;
            }
            this.updatedAt = Instant.now();
        }
    }

    /**
     * Mark post as ready after processing
     */
    public void markAsReady() {
        this.status = ProcessingStatus.READY;
        this.updatedAt = Instant.now();
    }

    /**
     * Mark post as failed
     */
    public void markAsFailed() {
        this.status = ProcessingStatus.FAILED;
        this.updatedAt = Instant.now();
    }

    /**
     * Record a view interaction
     */
    public void recordView() {
        this.stats.incrementViews();
        this.updatedAt = Instant.now();
    }

    /**
     * Record a like interaction
     */
    public void recordLike() {
        this.stats.incrementLikes();
        this.updatedAt = Instant.now();
    }

    /**
     * Record a share interaction
     */
    public void recordShare() {
        this.stats.incrementShares();
        this.updatedAt = Instant.now();
    }

    /**
     * Update the score
     */
    public void updateScore(double newScore) {
        this.stats.setScore(newScore);
        this.updatedAt = Instant.now();
    }

    /**
     * Update post content (for edits)
     */
    public void updateContent(String newContent) {
        if (newContent != null && !newContent.isBlank()) {
            this.content = newContent;
            this.updatedAt = Instant.now();
        }
    }

    // Validation methods
    private static void validateCreatorId(String creatorId) {
        if (creatorId == null || creatorId.isBlank()) {
            throw new IllegalArgumentException("Creator ID is required");
        }
    }

    private static void validateContent(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Post content is required");
        }
        if (content.length() > 10000) {
            throw new IllegalArgumentException("Post content too long (max 10000 characters)");
        }
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getCreatorId() {
        return creatorInfo != null ? creatorInfo.getCreatorId() : null;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public PostType getPostType() {
        return postType;
    }

    public List<String> getImageUrls() {
        return new ArrayList<>(imageUrls);
    }

    public List<String> getHashtags() {
        return new ArrayList<>(hashtags);
    }

    public List<String> getTags() {
        return new ArrayList<>(tags);
    }

    public List<String> getCategories() {
        return new ArrayList<>(categories);
    }

    public InteractionStats getStats() {
        return stats;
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

    public String getVisibility() {
        return visibility;
    }

    public String getLanguage() {
        return language;
    }

    public String getLocation() {
        return location;
    }

    public ProcessingStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

