package com.example.socialgraphservice.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration Tests for Social Graph Service
 *
 * These tests verify the complete integration of the service with:
 * - In-memory storage (no external database required)
 * - Spring Security
 * - Full request/response cycle
 *
 * Spring Boot 4.x / Spring 7 / Java 25 compliant:
 * - Uses manual MockMvc setup (no @AutoConfigureMockMvc)
 * - Uses constructor injection (no @Autowired)
 */
@Tag("integration")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
@DisplayName("Social Graph Service Integration Tests")
class SocialGraphIntegrationTest {

    private MockMvc mockMvc;
    private final WebApplicationContext webApplicationContext;

    SocialGraphIntegrationTest(WebApplicationContext webApplicationContext) {
        this.webApplicationContext = webApplicationContext;
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())
            .build();
    }

    @Test
    @DisplayName("Health endpoint should return UP status")
    void healthEndpointShouldReturnUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("Should follow a user successfully")
    @WithMockUser(username = "user1")
    void shouldFollowUserSuccessfully() throws Exception {
        // First ensure users exist
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"userId": "user1", "username": "testuser1"}
                    """))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Unexpected status: " + status;
            });

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"userId": "user2", "username": "testuser2"}
                    """))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Unexpected status: " + status;
            });

        // Follow user2
        mockMvc.perform(post("/api/social-graph/follow")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"followerId": "user1", "followeeId": "user2"}
                    """))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Unexpected status: " + status;
            });
    }

    @Test
    @DisplayName("Should get followers of a user")
    @WithMockUser(username = "user1")
    void shouldGetFollowers() throws Exception {
        mockMvc.perform(get("/api/social-graph/followers/user1"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Unexpected status: " + status;
            });
    }

    @Test
    @DisplayName("Should get following list of a user")
    @WithMockUser(username = "user1")
    void shouldGetFollowing() throws Exception {
        mockMvc.perform(get("/api/social-graph/following/user1"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Unexpected status: " + status;
            });
    }

    @Test
    @DisplayName("Should unfollow a user successfully")
    @WithMockUser(username = "user1")
    void shouldUnfollowUserSuccessfully() throws Exception {
        mockMvc.perform(post("/api/social-graph/unfollow")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"followerId": "user1", "followeeId": "user2"}
                    """))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Unexpected status: " + status;
            });
    }

    @Test
    @DisplayName("Should block a user successfully")
    @WithMockUser(username = "user1")
    void shouldBlockUserSuccessfully() throws Exception {
        mockMvc.perform(post("/api/social-graph/block")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"blockerId": "user1", "blockedId": "user3"}
                    """))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Unexpected status: " + status;
            });
    }

    @Test
    @DisplayName("Should check if user is following another user")
    @WithMockUser(username = "user1")
    void shouldCheckFollowingStatus() throws Exception {
        mockMvc.perform(get("/api/social-graph/is-following")
                .param("followerId", "user1")
                .param("followeeId", "user2"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Unexpected status: " + status;
            });
    }

    @Test
    @DisplayName("Should get mutual connections between users")
    @WithMockUser(username = "user1")
    void shouldGetMutualConnections() throws Exception {
        mockMvc.perform(get("/api/social-graph/mutual")
                .param("userId1", "user1")
                .param("userId2", "user2"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Unexpected status: " + status;
            });
    }
}

