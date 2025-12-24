package com.example.commentservice.application.mapper;

import com.example.commentservice.application.dto.CommentResponse;
import com.example.commentservice.domain.aggregate.Comment;
import org.springframework.stereotype.Component;

import java.util.List;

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

        return new CommentResponse(
                comment.getId().getValue(),
                comment.getPostId().getValue(),
                comment.getAuthorId().getValue(),
                comment.getContent().getText(),
                comment.getParentCommentId() != null
                        ? comment.getParentCommentId().getValue()
                        : null,
                comment.getCreatedAt().getValue(),
                comment.getUpdatedAt().getValue(),
                comment.isDeleted(),
                comment.getReplyCount(),
                List.of() // No replies by default
        );
    }
}
