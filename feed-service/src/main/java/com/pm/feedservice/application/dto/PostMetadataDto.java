package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Post;

/**
 * Metadata DTO for posts used in ML model ranking.
 * Contains interaction statistics and content metadata.
 */
public class PostMetadataDto {
    private String id;
    private String title;
    private String content;
    private String creatorId;
    private String postType;
    private int imageCount;
    private int hashtagCount;
    private String category;

    // Interaction stats
    private long views;
    private long likes;
    private long shares;
    private long comments;

    // Computed score from ML model
    private double score;

    public PostMetadataDto() {
    }

    public PostMetadataDto(String id, String title, String content, String creatorId,
                          String postType, int imageCount, int hashtagCount, String category,
                          long views, long likes, long shares, long comments, double score) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.creatorId = creatorId;
        this.postType = postType;
        this.imageCount = imageCount;
        this.hashtagCount = hashtagCount;
        this.category = category;
        this.views = views;
        this.likes = likes;
        this.shares = shares;
        this.comments = comments;
        this.score = score;
    }

    /**
     * Create DTO from Post domain object.
     */
    public static PostMetadataDto fromPost(Post post) {
        return new PostMetadataDto(
            post.getId(),
            post.getTitle(),
            post.getContent() != null ? post.getContent().substring(0, Math.min(200, post.getContent().length())) : "",
            post.getCreatorId(),
            post.getPostType() != null ? post.getPostType().name() : "TEXT_ONLY",
            post.getImageUrls() != null ? post.getImageUrls().size() : 0,
            post.getHashtags() != null ? post.getHashtags().size() : 0,
            post.getCategory(),
            post.getViews(),
            post.getLikes(),
            post.getShares(),
            0, // comments count (can be added later)
            post.getScore()
        );
    }

    /**
     * Convert DTO back to Post domain object with updated score.
     */
    public Post toPost() {
        return Post.builder()
            .id(id)
            .title(title)
            .content(content)
            .creatorId(creatorId)
            .postType(postType != null ? com.pm.feedservice.domain.content.PostType.valueOf(postType) : null)
            .category(category)
            .views(views)
            .likes(likes)
            .shares(shares)
            .score(score)
            .build();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public String getPostType() {
        return postType;
    }

    public void setPostType(String postType) {
        this.postType = postType;
    }

    public int getImageCount() {
        return imageCount;
    }

    public void setImageCount(int imageCount) {
        this.imageCount = imageCount;
    }

    public int getHashtagCount() {
        return hashtagCount;
    }

    public void setHashtagCount(int hashtagCount) {
        this.hashtagCount = hashtagCount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getViews() {
        return views;
    }

    public void setViews(long views) {
        this.views = views;
    }

    public long getLikes() {
        return likes;
    }

    public void setLikes(long likes) {
        this.likes = likes;
    }

    public long getShares() {
        return shares;
    }

    public void setShares(long shares) {
        this.shares = shares;
    }

    public long getComments() {
        return comments;
    }

    public void setComments(long comments) {
        this.comments = comments;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}

