package com.example.commentservice.application.mapper;

import com.example.commentservice.application.dto.CommentResponse;
import com.example.commentservice.domain.aggregate.Comment;
import org.springframework.stereotype.Component;

/**
 * Mapper between Domain entities and DTOs
 *
 * Application Layer:
 * - Translates between domain model and API representations
 * - Keeps the domain model isolated from external concerns
 * - Allows independent evolution of domain and API contracts
 */
@Component
public class CommentMapper {

    /**
     * Maps a Comment domain aggregate to a CommentResponse DTO.
     *
     * @param comment The domain comment
     * @return CommentResponse DTO
     */
    public CommentResponse toResponse(Comment comment) {
        if (comment == null) {
            return null;
        }

        CommentResponse response = new CommentResponse();
        response.setId(comment.getId().getValue());
        response.setPostId(comment.getPostId().getValue());
        response.setAuthorId(comment.getAuthorId().getValue());
        response.setContent(comment.getContent().getText());
        response.setParentCommentId(
            comment.getParentCommentId() != null
                ? comment.getParentCommentId().getValue()
                : null
        );
        response.setCreatedAt(comment.getCreatedAt().getValue());
        response.setUpdatedAt(comment.getUpdatedAt().getValue());
        response.setDeleted(comment.isDeleted());
        response.setReplyCount(comment.getReplyCount());

        return response;
    }
}

