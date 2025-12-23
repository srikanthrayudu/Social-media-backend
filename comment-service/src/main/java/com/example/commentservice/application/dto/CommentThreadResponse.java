package com.example.commentservice.application.dto;

import java.util.List;

/**
 * Data Transfer Object representing a complete comment thread.
 * Contains a comment and all its nested replies.
 */
public class CommentThreadResponse {

    private CommentResponse comment;
    private List<CommentThreadResponse> replies;

    public CommentThreadResponse() {
    }

    public CommentThreadResponse(CommentResponse comment, List<CommentThreadResponse> replies) {
        this.comment = comment;
        this.replies = replies;
    }

    public CommentResponse getComment() {
        return comment;
    }

    public void setComment(CommentResponse comment) {
        this.comment = comment;
    }

    public List<CommentThreadResponse> getReplies() {
        return replies;
    }

    public void setReplies(List<CommentThreadResponse> replies) {
        this.replies = replies;
    }
}

