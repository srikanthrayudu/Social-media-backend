package com.example.commentservice.application.dto;

/**
 * Data Transfer Object for creating a new top-level comment.
 *
 * Application Layer:
 * - Used to decouple API contracts from domain model
 * - Validation happens at the presentation layer
 * - Converted to domain objects by application services
 */
public class CreateCommentRequest {

    private String postId;
    private String authorId;
    private String content;

    // Default constructor for JSON deserialization
    public CreateCommentRequest() {
    }

    public CreateCommentRequest(String postId, String authorId, String content) {
        this.postId = postId;
        this.authorId = authorId;
        this.content = content;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}

