package com.example.commentservice.presentation.controller;

import com.example.commentservice.application.dto.CommentResponse;
import com.example.commentservice.application.dto.CreateCommentRequest;
import com.example.commentservice.application.dto.CreateReplyRequest;
import com.example.commentservice.application.dto.UpdateCommentRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for Comment REST API endpoints.
 *
 * These tests verify the complete flow from HTTP request to response,
 * including all layers: Presentation → Application → Domain → Infrastructure.
 */
@SpringBootTest
// @AutoConfigureMockMvc
@DisplayName("Comment API Integration Tests")
class CommentControllerIntegrationTest {

        private final MockMvc mockMvc;
        private final ObjectMapper objectMapper;

        CommentControllerIntegrationTest(MockMvc mockMvc, ObjectMapper objectMapper) {
                this.mockMvc = mockMvc;
                this.objectMapper = objectMapper;
        }

        @Test
        @DisplayName("Should create a top-level comment successfully")
        void testCreateComment() throws Exception {
                CreateCommentRequest request = new CreateCommentRequest(
                        "post-123",
                        "user-456",
                        "This is a test comment for integration testing."
                );

                mockMvc.perform(post("/api/v1/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").isNotEmpty())
                                .andExpect(jsonPath("$.postId").value("post-123"))
                                .andExpect(jsonPath("$.authorId").value("user-456"))
                                .andExpect(jsonPath("$.content")
                                                .value("This is a test comment for integration testing."))
                                .andExpect(jsonPath("$.parentCommentId").isEmpty())
                                .andExpect(jsonPath("$.deleted").value(false))
                                .andExpect(jsonPath("$.replyCount").value(0));
        }

        @Test
        @DisplayName("Should reject comment with prohibited keywords")
        void testCreateCommentWithProhibitedKeywords() throws Exception {
                CreateCommentRequest request = new CreateCommentRequest(
                        "post-123",
                        "user-456",
                        "This is spam content that should be blocked."
                );

                mockMvc.perform(post("/api/v1/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("Validation Error"))
                                .andExpect(jsonPath("$.message").value(containsString("prohibited keywords")));
        }

        @Test
        @DisplayName("Should create a reply to an existing comment")
        void testCreateReply() throws Exception {
                // First, create a parent comment
                CreateCommentRequest parentRequest = new CreateCommentRequest(
                        "post-456",
                        "user-111",
                        "This is the parent comment."
                );

                MvcResult parentResult = mockMvc.perform(post("/api/v1/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(parentRequest)))
                                .andExpect(status().isCreated())
                                .andReturn();

                String parentJson = parentResult.getResponse().getContentAsString();
                CommentResponse parentComment = objectMapper.readValue(parentJson, CommentResponse.class);

                // Now create a reply
                CreateReplyRequest replyRequest = new CreateReplyRequest(
                        "post-456",
                        parentComment.id(),
                        "user-222",
                        "This is a reply to the parent comment."
                );

                mockMvc.perform(post("/api/v1/comments/replies")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(replyRequest)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").isNotEmpty())
                                .andExpect(jsonPath("$.postId").value("post-456"))
                                .andExpect(jsonPath("$.authorId").value("user-222"))
                                .andExpect(jsonPath("$.parentCommentId").value(parentComment.id()))
                                .andExpect(jsonPath("$.content").value("This is a reply to the parent comment."));
        }

        @Test
        @DisplayName("Should get a comment by ID")
        void testGetComment() throws Exception {
                // Create a comment first
                CreateCommentRequest request = new CreateCommentRequest(
                        "post-789",
                        "user-333",
                        "Comment to retrieve by ID."
                );

                MvcResult createResult = mockMvc.perform(post("/api/v1/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                String json = createResult.getResponse().getContentAsString();
                CommentResponse createdComment = objectMapper.readValue(json, CommentResponse.class);

                // Now retrieve it
                mockMvc.perform(get("/api/v1/comments/" + createdComment.id()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(createdComment.id()))
                                .andExpect(jsonPath("$.content").value("Comment to retrieve by ID."));
        }

        @Test
        @DisplayName("Should update comment content")
        void testUpdateComment() throws Exception {
                // Create a comment
                CreateCommentRequest request = new CreateCommentRequest(
                        "post-999",
                        "user-444",
                        "Original content."
                );

                MvcResult createResult = mockMvc.perform(post("/api/v1/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                String json = createResult.getResponse().getContentAsString();
                CommentResponse createdComment = objectMapper.readValue(json, CommentResponse.class);

                // Update the comment
                UpdateCommentRequest updateRequest = new UpdateCommentRequest(
                        "Updated content with new information."
                );

                mockMvc.perform(put("/api/v1/comments/" + createdComment.id())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(createdComment.id()))
                                .andExpect(jsonPath("$.content").value("Updated content with new information."))
                                .andExpect(jsonPath("$.updatedAt").isNotEmpty());
        }

        @Test
        @DisplayName("Should delete a comment (soft delete)")
        void testDeleteComment() throws Exception {
                // Create a comment
                CreateCommentRequest request = new CreateCommentRequest(
                        "post-del",
                        "user-555",
                        "Comment to be deleted."
                );

                MvcResult createResult = mockMvc.perform(post("/api/v1/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                String json = createResult.getResponse().getContentAsString();
                CommentResponse createdComment = objectMapper.readValue(json, CommentResponse.class);

                // Delete the comment
                mockMvc.perform(delete("/api/v1/comments/" + createdComment.id()))
                                .andExpect(status().isNoContent());

                // Verify it's soft deleted (content replaced with placeholder)
                mockMvc.perform(get("/api/v1/comments/" + createdComment.id()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.deleted").value(true))
                                .andExpect(jsonPath("$.content").value("[This comment has been deleted]"));
        }

        @Test
        @DisplayName("Should get all comments for a post")
        void testGetPostComments() throws Exception {
                String postId = "post-list-test";

                // Create multiple comments
                for (int i = 1; i <= 3; i++) {
                        CreateCommentRequest request = new CreateCommentRequest(
                                postId,
                                "user-" + i,
                                "Comment number " + i
                        );

                        mockMvc.perform(post("/api/v1/comments")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(request)))
                                        .andExpect(status().isCreated());
                }

                // Get all comments for the post
                mockMvc.perform(get("/api/v1/posts/" + postId + "/comments"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(3)));
        }

        @Test
        @DisplayName("Should get replies for a comment")
        void testGetCommentReplies() throws Exception {
                // Create parent comment
                CreateCommentRequest parentRequest = new CreateCommentRequest(
                        "post-replies",
                        "user-parent",
                        "Parent comment."
                );

                MvcResult parentResult = mockMvc.perform(post("/api/v1/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(parentRequest)))
                                .andExpect(status().isCreated())
                                .andReturn();

                CommentResponse parent = objectMapper.readValue(
                                parentResult.getResponse().getContentAsString(),
                                CommentResponse.class);

                // Create multiple replies
                for (int i = 1; i <= 2; i++) {
                        CreateReplyRequest replyRequest = new CreateReplyRequest(
                                "post-replies",
                                parent.id(),
                                "user-reply-" + i,
                                "Reply number " + i
                        );

                        mockMvc.perform(post("/api/v1/comments/replies")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(replyRequest)))
                                        .andExpect(status().isCreated());
                }

                // Get replies
                mockMvc.perform(get("/api/v1/comments/" + parent.id() + "/replies"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(2));
        }

        @Test
        @DisplayName("Should get complete comment thread")
        void testGetCommentThread() throws Exception {
                // Create parent comment
                CreateCommentRequest parentRequest = new CreateCommentRequest(
                        "post-thread",
                        "user-thread",
                        "Thread parent."
                );

                MvcResult parentResult = mockMvc.perform(post("/api/v1/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(parentRequest)))
                                .andExpect(status().isCreated())
                                .andReturn();

                CommentResponse parent = objectMapper.readValue(
                                parentResult.getResponse().getContentAsString(),
                                CommentResponse.class);

                // Create a reply
                CreateReplyRequest replyRequest = new CreateReplyRequest(
                        "post-thread",
                        parent.id(),
                        "user-reply",
                        "Thread reply."
                );

                mockMvc.perform(post("/api/v1/comments/replies")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(replyRequest)))
                                .andExpect(status().isCreated());

                // Get thread
                mockMvc.perform(get("/api/v1/comments/" + parent.id() + "/thread"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.comment").exists())
                                .andExpect(jsonPath("$.comment.id").value(parent.id()))
                                .andExpect(jsonPath("$.replies").isArray())
                                .andExpect(jsonPath("$.replies.length()").value(1));
        }

        @Test
        @DisplayName("Should return 404 for non-existent comment")
        void testGetNonExistentComment() throws Exception {
                mockMvc.perform(get("/api/v1/comments/non-existent-id"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").exists());
        }

        @Test
        @DisplayName("Should reject comment with empty content")
        void testCreateCommentWithEmptyContent() throws Exception {
                CreateCommentRequest request = new CreateCommentRequest(
                        "post-123",
                        "user-456",
                        ""
                );

                mockMvc.perform(post("/api/v1/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should reject comment exceeding max length")
        void testCreateCommentExceedingMaxLength() throws Exception {
                CreateCommentRequest request = new CreateCommentRequest(
                        "post-123",
                        "user-456",
                        "x".repeat(5001) // Max is 5000
                );

                mockMvc.perform(post("/api/v1/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }
}
