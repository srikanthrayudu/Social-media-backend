package com.example.commentservice.application.service;

import com.example.commentservice.application.dto.*;
import com.example.commentservice.domain.aggregate.Comment;
import com.example.commentservice.domain.repository.CommentRepository;
import com.example.commentservice.domain.valueobject.CommentId;
import com.example.commentservice.domain.valueobject.PostId;
import com.example.commentservice.infrastructure.persistence.InMemoryCommentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for CommentApplicationService.
 * Tests use case orchestration with real dependencies.
 */
@SpringBootTest
class CommentApplicationServiceIntegrationTest {

    @Autowired
    private CommentApplicationService applicationService;

    @Autowired
    private CommentRepository commentRepository;

    @BeforeEach
    void setUp() {
        // Clear in-memory storage before each test
        if (commentRepository instanceof InMemoryCommentRepository) {
            ((InMemoryCommentRepository) commentRepository).clearAll();
        }
    }

    @Test
    void shouldCreateComment() {
        CreateCommentRequest request = new CreateCommentRequest(
            "post-001",
            "user-001",
            "This is a test comment"
        );

        CommentResponse response = applicationService.addComment(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("post-001", response.getPostId());
        assertEquals("user-001", response.getAuthorId());
        assertEquals("This is a test comment", response.getContent());
        assertFalse(response.isDeleted());
    }

    @Test
    void shouldRejectCommentWithProhibitedKeyword() {
        CreateCommentRequest request = new CreateCommentRequest(
            "post-001",
            "user-001",
            "This is spam content"
        );

        assertThrows(IllegalArgumentException.class, () ->
            applicationService.addComment(request)
        );
    }

    @Test
    void shouldCreateReply() {
        // Create parent comment
        CreateCommentRequest parentRequest = new CreateCommentRequest(
            "post-001",
            "user-001",
            "Parent comment"
        );
        CommentResponse parent = applicationService.addComment(parentRequest);

        // Create reply
        CreateReplyRequest replyRequest = new CreateReplyRequest(
            "post-001",
            parent.getId(),
            "user-002",
            "Reply to parent"
        );
        CommentResponse reply = applicationService.replyToComment(replyRequest);

        assertNotNull(reply);
        assertEquals(parent.getId(), reply.getParentCommentId());
        assertEquals("Reply to parent", reply.getContent());
    }

    @Test
    void shouldNotReplyToDeletedComment() {
        // Create and delete parent
        CreateCommentRequest parentRequest = new CreateCommentRequest(
            "post-001",
            "user-001",
            "Parent comment"
        );
        CommentResponse parent = applicationService.addComment(parentRequest);
        applicationService.deleteComment(parent.getId());

        // Try to reply
        CreateReplyRequest replyRequest = new CreateReplyRequest(
            "post-001",
            parent.getId(),
            "user-002",
            "This should fail"
        );

        assertThrows(IllegalStateException.class, () ->
            applicationService.replyToComment(replyRequest)
        );
    }

    @Test
    void shouldUpdateComment() {
        CreateCommentRequest createRequest = new CreateCommentRequest(
            "post-001",
            "user-001",
            "Original content"
        );
        CommentResponse created = applicationService.addComment(createRequest);

        UpdateCommentRequest updateRequest = new UpdateCommentRequest("Updated content");
        CommentResponse updated = applicationService.updateComment(created.getId(), updateRequest);

        assertEquals("Updated content", updated.getContent());
    }

    @Test
    void shouldDeleteComment() {
        CreateCommentRequest request = new CreateCommentRequest(
            "post-001",
            "user-001",
            "Comment to delete"
        );
        CommentResponse created = applicationService.addComment(request);

        applicationService.deleteComment(created.getId());

        CommentResponse retrieved = applicationService.getComment(created.getId());
        assertTrue(retrieved.isDeleted());
        assertEquals("[This comment has been deleted]", retrieved.getContent());
    }

    @Test
    void shouldGetPostComments() {
        // Create multiple comments on same post
        for (int i = 1; i <= 3; i++) {
            CreateCommentRequest request = new CreateCommentRequest(
                "post-001",
                "user-001",
                "Comment " + i
            );
            applicationService.addComment(request);
        }

        List<CommentResponse> comments = applicationService.getPostComments("post-001");

        assertEquals(3, comments.size());
    }

    @Test
    void shouldGetCommentThread() {
        // Create parent comment
        CreateCommentRequest parentRequest = new CreateCommentRequest(
            "post-001",
            "user-001",
            "Parent comment"
        );
        CommentResponse parent = applicationService.addComment(parentRequest);

        // Create replies
        for (int i = 1; i <= 2; i++) {
            CreateReplyRequest replyRequest = new CreateReplyRequest(
                "post-001",
                parent.getId(),
                "user-002",
                "Reply " + i
            );
            applicationService.replyToComment(replyRequest);
        }

        CommentThreadResponse thread = applicationService.getCommentThread(parent.getId());

        assertNotNull(thread);
        assertEquals(parent.getId(), thread.getComment().getId());
        assertEquals(2, thread.getReplies().size());
    }

    @Test
    void shouldGetCommentReplies() {
        // Create parent
        CreateCommentRequest parentRequest = new CreateCommentRequest(
            "post-001",
            "user-001",
            "Parent comment"
        );
        CommentResponse parent = applicationService.addComment(parentRequest);

        // Create replies
        for (int i = 1; i <= 3; i++) {
            CreateReplyRequest replyRequest = new CreateReplyRequest(
                "post-001",
                parent.getId(),
                "user-002",
                "Reply " + i
            );
            applicationService.replyToComment(replyRequest);
        }

        List<CommentResponse> replies = applicationService.getCommentReplies(parent.getId());

        assertEquals(3, replies.size());
    }
}

