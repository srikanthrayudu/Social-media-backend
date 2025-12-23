package com.example.commentservice.application.dto;

/**
 * Data Transfer Object for creating a reply to an existing comment.
 */
public class CreateReplyRequest {

    private String postId;
    private String parentCommentId;
    private String authorId;
    private String content;

    public CreateReplyRequest() {
    }

    public CreateReplyRequest(String postId, String parentCommentId, String authorId, String content) {
        this.postId = postId;
        this.parentCommentId = parentCommentId;
        this.authorId = authorId;
        this.content = content;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getParentCommentId() {
        return parentCommentId;
    }

    public void setParentCommentId(String parentCommentId) {
        this.parentCommentId = parentCommentId;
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

