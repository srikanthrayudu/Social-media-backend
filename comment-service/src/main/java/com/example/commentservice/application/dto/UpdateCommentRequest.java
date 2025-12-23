package com.example.commentservice.application.dto;

/**
 * Data Transfer Object for updating comment content.
 */
public class UpdateCommentRequest {

    private String content;

    public UpdateCommentRequest() {
    }

    public UpdateCommentRequest(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}

