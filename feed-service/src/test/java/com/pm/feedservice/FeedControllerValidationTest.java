package com.pm.feedservice;

import com.pm.feedservice.application.controller.FeedController;
import com.pm.feedservice.infrastructure.exception.GlobalExceptionHandler;
import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.infrastructure.cache.CategoryWeightsStore;
import com.pm.feedservice.application.feed.FeedService;
import com.pm.feedservice.application.recommendation.RecommendationService;
import com.pm.feedservice.application.interaction.InteractionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FeedController.class)
@Import(GlobalExceptionHandler.class)
class FeedControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeedService feedService;

    @MockBean
    private RecommendationService recommendationService;

    @MockBean
    private InteractionService interactionService;

    @MockBean
    private CategoryWeightsStore categoryWeightsStore;

    @Test
    @DisplayName("Missing userId -> 400 Bad Request with JSON error")
    void missingUserId() throws Exception {
        mockMvc.perform(get("/feed").param("count", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad request"));
    }

    @Test
    @DisplayName("Invalid count -> 400 Bad Request with JSON error")
    void invalidCount() throws Exception {
        mockMvc.perform(get("/feed").param("userId", "u1").param("count", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation failed"));
    }

    @Test
    @DisplayName("Valid request -> 200 OK with JSON array")
    void validRequest() throws Exception {
        Mockito.when(feedService.getFeed(anyString(), anyInt())).thenReturn(List.of(
                Reel.builder().id("1").title("A").category("Tech").views(1).likes(1).watchTime(10).shares(0).score(0.5).build()
        ));

        mockMvc.perform(get("/feed").param("userId", "u1").param("count", "5"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].title").value("A"))
                .andExpect(jsonPath("$[0].category").value("Tech"));
    }

    @Test
    @DisplayName("Non-integer count -> 400 Bad Request with JSON error")
    void nonIntegerCount() throws Exception {
        mockMvc.perform(get("/feed").param("userId", "u1").param("count", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad request"));
    }
}
