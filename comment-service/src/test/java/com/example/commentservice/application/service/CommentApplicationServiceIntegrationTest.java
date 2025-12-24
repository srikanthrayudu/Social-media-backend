package com.example.commentservice.application.service;

import com.example.commentservice.application.dto.*;
import com.example.commentservice.domain.aggregate.Comment;
import com.example.commentservice.domain.repository.CommentRepository;
import com.example.commentservice.domain.valueobject.CommentId;
import com.example.commentservice.domain.valueobject.PostId;
import com.example.commentservice.infrastructure.persistence.InMemoryCommentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for CommentApplicationService.
 * Tests use case orchestration with real dependencies.
 */
@SpringBootTest
class CommentApplicationServiceIntegrationTest {

    private final CommentApplicationService applicationService;
    private final CommentRepository commentRepository;

    CommentApplicationServiceIntegrationTest(CommentApplicationService applicationService, CommentRepository commentRepository) {
        this.applicationService = applicationService;
        this.commentRepository = commentRepository;
    }

    @BeforeEach
    void setUp() {
        // Clear in-memory storage before each test
        if (commentRepository instanceof InMemoryCommentRepository repo) {
            repo.clearAll();
        }
    }

    @Test
    void shouldCreateComment() {
        CreateCommentRequest request = new CreateCommentRequest(
                "post-001",
                "user-001",
                "This is a test comment");

        CommentResponse response = applicationService.addComment(request);

        assertNotNull(response);
        assertNotNull(response.id());
        assertEquals("post-001", response.postId());
        assertEquals("user-001", response.authorId());
        assertEquals("This is a test comment", response.content());
        assertFalse(response.deleted());
    }

    @Test
    void shouldRejectCommentWithProhibitedKeyword() {
        CreateCommentRequest request = new CreateCommentRequest(
                "post-001",
                "user-001",
                "This is spam content");

        assertThrows(IllegalArgumentException.class, () -> applicationService.addComment(request));
    }

    @Test
    void shouldCreateReply() {
        // Create parent comment
        CreateCommentRequest parentRequest = new CreateCommentRequest(
                "post-001",
                "user-001",
                "Parent comment");
        CommentResponse parent = applicationService.addComment(parentRequest);

        // Create reply
        CreateReplyRequest replyRequest = new CreateReplyRequest(
                "post-001",
                parent.id(),
                "user-002",
                "Reply to parent");
        CommentResponse reply = applicationService.replyToComment(replyRequest);

        assertNotNull(reply);
        assertEquals(parent.id(), reply.parentCommentId());
        assertEquals("Reply to parent", reply.content());
    }

    @Test
    void shouldNotReplyToDeletedComment() {
        // Create and delete parent
        CreateCommentRequest parentRequest = new CreateCommentRequest(
                "post-001",
                "user-001",
                "Parent comment");
        CommentResponse parent = applicationService.addComment(parentRequest);
        applicationService.deleteComment(parent.id());

        // Try to reply
        CreateReplyRequest replyRequest = new CreateReplyRequest(
                "post-001",
                parent.id(),
                "user-002",
                "This should fail");

        assertThrows(IllegalStateException.class, () -> applicationService.replyToComment(replyRequest));
    }

    @Test
    void shouldUpdateComment() {
        CreateCommentRequest createRequest = new CreateCommentRequest(
                "post-001",
                "user-001",
                "Original content");
        CommentResponse created = applicationService.addComment(createRequest);

        UpdateCommentRequest updateRequest = new UpdateCommentRequest("Updated content");
        CommentResponse updated = applicationService.updateComment(created.id(), updateRequest);

        assertEquals("Updated content", updated.content());
    }

    @Test
    void shouldDeleteComment() {
        CreateCommentRequest request = new CreateCommentRequest(
                "post-001",
                "user-001",
                "Comment to delete");
        CommentResponse created = applicationService.addComment(request);

        applicationService.deleteComment(created.id());

        CommentResponse retrieved = applicationService.getComment(created.id());
        assertTrue(retrieved.deleted());
        assertEquals("[This comment has been deleted]", retrieved.content());
    }

    @Test
    void shouldGetPostComments() {
        // Create multiple comments on same post
        for (int i = 1; i <= 3; i++) {
            CreateCommentRequest request = new CreateCommentRequest(
                    "post-001",
                    "user-001",
                    "Comment " + i);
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
                "Parent comment");
        CommentResponse parent = applicationService.addComment(parentRequest);

        // Create replies
        for (int i = 1; i <= 2; i++) {
            CreateReplyRequest replyRequest = new CreateReplyRequest(
                    "post-001",
                    parent.id(),
                    "user-002",
                    "Reply " + i);
            applicationService.replyToComment(replyRequest);
        }

        CommentThreadResponse thread = applicationService.getCommentThread(parent.id());

        assertNotNull(thread);
        assertEquals(parent.id(), thread.comment().id());
        assertEquals(2, thread.replies().size());
    }

    @Test
    void shouldGetCommentReplies() {
        // Create parent
        CreateCommentRequest parentRequest = new CreateCommentRequest(
                "post-001",
                "user-001",
                "Parent comment");
        CommentResponse parent = applicationService.addComment(parentRequest);

        // Create replies
        for (int i = 1; i <= 3; i++) {
            CreateReplyRequest replyRequest = new CreateReplyRequest(
                    "post-001",
                    parent.id(),
                    "user-002",
                    "Reply " + i);
            applicationService.replyToComment(replyRequest);
        }

        List<CommentResponse> replies = applicationService.getCommentReplies(parent.id());

        assertEquals(3, replies.size());
    }
}
