package com.example.commentservice.domain.aggregate;

import com.example.commentservice.domain.valueobject.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Comment aggregate root.
 * Tests business rules and domain invariants.
 */
class CommentTest {

    private final PostId testPostId = PostId.of("post-123");
    private final UserId testUserId = UserId.of("user-456");
    private final Content testContent = Content.of("Test comment content");

    @Test
    void shouldCreateTopLevelComment() {
        Comment comment = Comment.createTopLevelComment(testPostId, testUserId, testContent);

        assertNotNull(comment);
        assertNotNull(comment.getId());
        assertEquals(testPostId, comment.getPostId());
        assertEquals(testUserId, comment.getAuthorId());
        assertEquals(testContent, comment.getContent());
        assertNull(comment.getParentCommentId());
        assertTrue(comment.isTopLevel());
        assertFalse(comment.isReply());
        assertFalse(comment.isDeleted());
    }

    @Test
    void shouldCreateReply() {
        CommentId parentId = CommentId.generate();
        Comment reply = Comment.createReply(testPostId, testUserId, testContent, parentId);

        assertNotNull(reply);
        assertEquals(parentId, reply.getParentCommentId());
        assertFalse(reply.isTopLevel());
        assertTrue(reply.isReply());
    }

    @Test
    void shouldRejectReplyWithoutParent() {
        assertThrows(IllegalArgumentException.class, () ->
            Comment.createReply(testPostId, testUserId, testContent, null)
        );
    }

    @Test
    void shouldUpdateContent() {
        Comment comment = Comment.createTopLevelComment(testPostId, testUserId, testContent);
        Content newContent = Content.of("Updated content");

        comment.updateContent(newContent);

        assertEquals(newContent, comment.getContent());
    }

    @Test
    void shouldNotUpdateDeletedComment() {
        Comment comment = Comment.createTopLevelComment(testPostId, testUserId, testContent);
        comment.delete();

        Content newContent = Content.of("Should not work");

        assertThrows(IllegalStateException.class, () ->
            comment.updateContent(newContent)
        );
    }

    @Test
    void shouldSoftDeleteComment() {
        Comment comment = Comment.createTopLevelComment(testPostId, testUserId, testContent);

        comment.delete();

        assertTrue(comment.isDeleted());
        assertEquals("[This comment has been deleted]", comment.getContent().getText());
    }

    @Test
    void shouldNotDeleteAlreadyDeletedComment() {
        Comment comment = Comment.createTopLevelComment(testPostId, testUserId, testContent);
        comment.delete();

        assertThrows(IllegalStateException.class, comment::delete);
    }

    @Test
    void shouldAddChildComment() {
        Comment parent = Comment.createTopLevelComment(testPostId, testUserId, testContent);
        CommentId childId = CommentId.generate();

        parent.addChildComment(childId);

        assertEquals(1, parent.getReplyCount());
        assertTrue(parent.hasReplies());
        assertTrue(parent.getChildCommentIds().contains(childId));
    }

    @Test
    void shouldNotAddChildToDeletedComment() {
        Comment parent = Comment.createTopLevelComment(testPostId, testUserId, testContent);
        parent.delete();

        CommentId childId = CommentId.generate();

        assertThrows(IllegalStateException.class, () ->
            parent.addChildComment(childId)
        );
    }

    @Test
    void shouldImplementIdentityEquality() {
        Comment comment1 = Comment.createTopLevelComment(testPostId, testUserId, testContent);
        Comment comment2 = Comment.createTopLevelComment(testPostId, testUserId, testContent);

        // Different comments should not be equal even with same content
        assertNotEquals(comment1, comment2);

        // Same comment should equal itself
        assertEquals(comment1, comment1);
    }
}

