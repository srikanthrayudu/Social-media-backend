package com.pm.feedservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pm.feedservice.application.controller.FeedController;
import com.pm.feedservice.infrastructure.exception.GlobalExceptionHandler;
import com.pm.feedservice.application.dto.InteractionRequest;
import com.pm.feedservice.domain.interaction.InteractionType;
import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.infrastructure.cache.CategoryWeightsStore;
import com.pm.feedservice.application.feed.FeedService;
import com.pm.feedservice.application.recommendation.RecommendationService;
import com.pm.feedservice.application.interaction.InteractionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FeedController.class)
@Import(GlobalExceptionHandler.class)
class FeedControllerRecommendAndInteractionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FeedService feedService;

    @MockBean
    private RecommendationService recommendationService;

    @MockBean
    private InteractionService interactionService;

    @MockBean
    private CategoryWeightsStore categoryWeightsStore;

    @Test
    @DisplayName("GET /recommend proxies to getRecommendations and returns data")
    void recommendEndpoint() throws Exception {
        Mockito.when(recommendationService.getRecommendations(anyString(), anyInt())).thenReturn(List.of(
                Reel.builder().id("r1").title("Recom").category("Music").views(10).likes(2).watchTime(15).shares(1).score(0.9).build()
        ));

        mockMvc.perform(get("/recommend").param("userId", "42").param("count", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value("r1"))
                .andExpect(jsonPath("$[0].category").value("Music"));
    }

    @Test
    @DisplayName("POST /interaction accepts request and forwards to service")
    void interactionEndpoint() throws Exception {
        InteractionRequest req = new InteractionRequest("42", "r1", InteractionType.LIKE, 1L, null);

        mockMvc.perform(post("/interaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(req)))
                .andExpect(status().isAccepted());

        ArgumentCaptor<InteractionRequest> captor = ArgumentCaptor.forClass(InteractionRequest.class);
        Mockito.verify(interactionService, times(1)).recordInteraction(captor.capture());
        InteractionRequest captured = captor.getValue();
        // Basic assertions on forwarded payload
        org.junit.jupiter.api.Assertions.assertEquals("42", captured.getUserId());
        org.junit.jupiter.api.Assertions.assertEquals("r1", captured.getReelId());
        org.junit.jupiter.api.Assertions.assertEquals(InteractionType.LIKE, captured.getType());
    }
}

