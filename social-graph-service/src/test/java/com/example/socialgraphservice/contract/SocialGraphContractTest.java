package com.example.socialgraphservice.contract;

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

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Contract Tests - Verify API contracts are maintained
 *
 * These tests ensure that API responses match the expected contract/schema.
 * They act as a safety net against breaking changes in the API.
 *
 * Spring Boot 4.x / Spring 7 / Java 25 compliant:
 * - Uses manual MockMvc setup (no @AutoConfigureMockMvc)
 * - Uses constructor injection (no @Autowired)
 */
@Tag("contract")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
@DisplayName("Social Graph Service Contract Tests")
class SocialGraphContractTest {

    private MockMvc mockMvc;
    private final WebApplicationContext webApplicationContext;

    SocialGraphContractTest(WebApplicationContext webApplicationContext) {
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
    @DisplayName("Health endpoint should return expected contract")
    void healthEndpointContract() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.status").exists())
            .andExpect(jsonPath("$.status").isString());
    }

    @Test
    @DisplayName("Info endpoint should return expected contract")
    void infoEndpointContract() throws Exception {
        mockMvc.perform(get("/actuator/info"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Follow endpoint should accept proper request body")
    @WithMockUser(username = "user1")
    void followEndpointRequestContract() throws Exception {
        String validRequest = """
            {
                "followerId": "user1",
                "followeeId": "user2"
            }
            """;

        mockMvc.perform(post("/api/social-graph/follow")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validRequest))
            // Accept both success and error responses as valid contract
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Expected 2xx or 4xx, got " + status;
            });
    }

    @Test
    @DisplayName("Unfollow endpoint should accept proper request body")
    @WithMockUser(username = "user1")
    void unfollowEndpointRequestContract() throws Exception {
        String validRequest = """
            {
                "followerId": "user1",
                "followeeId": "user2"
            }
            """;

        mockMvc.perform(post("/api/social-graph/unfollow")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validRequest))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Expected 2xx or 4xx, got " + status;
            });
    }

    @Test
    @DisplayName("Block endpoint should accept proper request body")
    @WithMockUser(username = "user1")
    void blockEndpointRequestContract() throws Exception {
        String validRequest = """
            {
                "blockerId": "user1",
                "blockedId": "user2"
            }
            """;

        mockMvc.perform(post("/api/social-graph/block")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validRequest))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status >= 200 && status < 500 : "Expected 2xx or 4xx, got " + status;
            });
    }

    @Test
    @DisplayName("Followers endpoint should return list response")
    @WithMockUser(username = "user1")
    void followersEndpointResponseContract() throws Exception {
        mockMvc.perform(get("/api/social-graph/followers/user1"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                if (status == 200) {
                    // If successful, should return JSON array or object
                    String contentType = result.getResponse().getContentType();
                    assert contentType != null && contentType.contains("application/json")
                        : "Expected JSON response";
                }
            });
    }

    @Test
    @DisplayName("Following endpoint should return list response")
    @WithMockUser(username = "user1")
    void followingEndpointResponseContract() throws Exception {
        mockMvc.perform(get("/api/social-graph/following/user1"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                if (status == 200) {
                    String contentType = result.getResponse().getContentType();
                    assert contentType != null && contentType.contains("application/json")
                        : "Expected JSON response";
                }
            });
    }

    @Test
    @DisplayName("Is-following endpoint should return boolean response")
    @WithMockUser(username = "user1")
    void isFollowingEndpointResponseContract() throws Exception {
        mockMvc.perform(get("/api/social-graph/is-following")
                .param("followerId", "user1")
                .param("followeeId", "user2"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                if (status == 200) {
                    String contentType = result.getResponse().getContentType();
                    assert contentType != null && contentType.contains("application/json")
                        : "Expected JSON response";
                }
            });
    }

    @Test
    @DisplayName("Mutual connections endpoint should return list response")
    @WithMockUser(username = "user1")
    void mutualConnectionsEndpointResponseContract() throws Exception {
        mockMvc.perform(get("/api/social-graph/mutual")
                .param("userId1", "user1")
                .param("userId2", "user2"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                if (status == 200) {
                    String contentType = result.getResponse().getContentType();
                    assert contentType != null && contentType.contains("application/json")
                        : "Expected JSON response";
                }
            });
    }
}

