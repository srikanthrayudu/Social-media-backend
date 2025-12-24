package com.pm.feedservice.domain.content;

/**
 * Unified feed item that can represent either a Reel or a Post.
 * Used for combined home feed that shows mixed content types.
 */
public class FeedItem {
    private String id;
    private MediaType type;  // REEL or POST
    private String title;
    private String creatorId;
    private String category;
    private double score;
    private long views;
    private long likes;
    private long shares;

    // Content reference - either Reel or Post
    private Reel reel;
    private Post post;

    public FeedItem() {
    }

    // Constructor for Reel
    public FeedItem(Reel reel) {
        this.type = MediaType.REEL;
        this.reel = reel;
        this.id = reel.getId();
        this.title = reel.getTitle();
        this.creatorId = reel.getCreatorId();
        this.category = reel.getCategory();
        this.score = reel.getScore();
        this.views = reel.getViews();
        this.likes = reel.getLikes();
        this.shares = reel.getShares();
    }

    // Constructor for Post
    public FeedItem(Post post) {
        this.type = MediaType.POST;
        this.post = post;
        this.id = post.getId();
        this.title = post.getTitle();
        this.creatorId = post.getCreatorId();
        this.category = post.getCategory();
        this.score = post.getScore();
        this.views = post.getViews();
        this.likes = post.getLikes();
        this.shares = post.getShares();
    }

    // Factory methods
    public static FeedItem fromReel(Reel reel) {
        return new FeedItem(reel);
    }

    public static FeedItem fromPost(Post post) {
        return new FeedItem(post);
    }

    // Type checks
    public boolean isReel() {
        return type == MediaType.REEL;
    }

    public boolean isPost() {
        return type == MediaType.POST;
    }

    // Getters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public MediaType getType() {
        return type;
    }

    public void setType(MediaType type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
        // Update score in underlying content
        if (reel != null) {
            reel.setScore(score);
        }
        if (post != null) {
            post.setScore(score);
        }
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

    public Reel getReel() {
        return reel;
    }

    public void setReel(Reel reel) {
        this.reel = reel;
    }

    public Post getPost() {
        return post;
    }

    public void setPost(Post post) {
        this.post = post;
    }

    @Override
    public String toString() {
        return "FeedItem{" +
                "id='" + id + '\'' +
                ", type=" + type +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", score=" + score +
                '}';
    }
}

