package com.pm.mediaservice.presentation;

import com.pm.mediaservice.application.dto.ReelResponse;
import com.pm.mediaservice.application.service.ReelApplicationService;
import com.pm.mediaservice.application.service.ChunkedUploadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller layer tests for MediaController
 * Uses MockitoExtension instead of @MockBean for Java 25 compatibility
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MediaController Tests")
class MediaControllerTest {

        private MockMvc mockMvc;

        @Mock
        private ReelApplicationService applicationService;

        @Mock
        private ChunkedUploadService chunkedUploadService;

        @Mock
        private com.pm.mediaservice.infrastructure.external.UserServiceClient userServiceClient;

        @BeforeEach
        void setUp() {
                MediaController controller = new MediaController(applicationService, chunkedUploadService,
                                userServiceClient);
                org.springframework.validation.beanvalidation.LocalValidatorFactoryBean validator = new org.springframework.validation.beanvalidation.LocalValidatorFactoryBean();
                validator.afterPropertiesSet();

                mockMvc = MockMvcBuilders.standaloneSetup(controller)
                                .setValidator(validator)
                                .setCustomArgumentResolvers(
                                                new org.springframework.web.method.support.HandlerMethodArgumentResolver() {
                                                        @Override
                                                        public boolean supportsParameter(
                                                                        org.springframework.core.MethodParameter parameter) {
                                                                return parameter.hasParameterAnnotation(
                                                                                org.springframework.security.core.annotation.AuthenticationPrincipal.class);
                                                        }

                                                        @Override
                                                        public Object resolveArgument(
                                                                        org.springframework.core.MethodParameter parameter,
                                                                        org.springframework.web.method.support.ModelAndViewContainer mavContainer,
                                                                        org.springframework.web.context.request.NativeWebRequest webRequest,
                                                                        org.springframework.web.bind.support.WebDataBinderFactory binderFactory) {
                                                                return new com.pm.mediaservice.security.AuthenticatedUser(
                                                                                "user-123", "testuser",
                                                                                java.util.Collections.emptyList());
                                                        }
                                                })
                                .build();

                // Default mocks for user validation
                lenient().when(userServiceClient.userExists(anyString())).thenReturn(true);
                lenient().when(userServiceClient.getUserQuota(anyString()))
                                .thenReturn(com.pm.mediaservice.infrastructure.external.UserQuotaDTO.defaultQuota());
        }

        @Test
        @DisplayName("Should upload reel successfully")
        void shouldUploadReelSuccessfully() throws Exception {
                // Given
                MockMultipartFile file = new MockMultipartFile(
                                "file",
                                "test-video.mp4",
                                "video/mp4",
                                "test video content".getBytes());

                ReelResponse response = createMockReelResponse(1L);
                when(applicationService.uploadReel(any(), any())).thenReturn(response);

                // When & Then
                mockMvc.perform(multipart("/v1/media/reels")
                                .file(file)
                                .param("creatorId", "user-123")
                                .param("title", "Test Reel")
                                .param("description", "Test description")
                                .param("hashtags", "tech", "coding")
                                .param("tags", "tutorial")
                                .param("language", "en")
                                .param("visibility", "PUBLIC")
                                .param("location", "New York"))
                                .andExpect(status().isCreated())
                                .andExpect(header().string("Location", "/v1/media/reels/1"))
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.title").value("Test Reel"));

                verify(applicationService).uploadReel(any(), any());
        }

        @Test
        @DisplayName("Should get reel by ID")
        void shouldGetReelById() throws Exception {
                // Given
                ReelResponse response = createMockReelResponse(1L);
                when(applicationService.getReelById(1L)).thenReturn(response);

                // When & Then
                mockMvc.perform(get("/v1/media/reels/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.title").value("Test Reel"))
                                .andExpect(jsonPath("$.creatorId").value("user-123"));

                verify(applicationService).getReelById(1L);
        }

        @Test
        @DisplayName("Should list all reels with default pagination")
        void shouldListAllReelsWithDefaultPagination() throws Exception {
                // Given
                List<ReelResponse> reels = Arrays.asList(
                                createMockReelResponse(1L),
                                createMockReelResponse(2L));
                when(applicationService.listReels(0, 20)).thenReturn(reels);

                // When & Then
                mockMvc.perform(get("/v1/media/reels"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(2))
                                .andExpect(jsonPath("$[0].id").value(1))
                                .andExpect(jsonPath("$[1].id").value(2));

                verify(applicationService).listReels(0, 20);
        }

        @Test
        @DisplayName("Should list reels with custom pagination")
        void shouldListReelsWithCustomPagination() throws Exception {
                // Given
                List<ReelResponse> reels = Arrays.asList(createMockReelResponse(1L));
                when(applicationService.listReels(1, 10)).thenReturn(reels);

                // When & Then
                mockMvc.perform(get("/v1/media/reels")
                                .param("page", "1")
                                .param("size", "10"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray());

                verify(applicationService).listReels(1, 10);
        }

        @Test
        @DisplayName("Should list reels by creator")
        void shouldListReelsByCreator() throws Exception {
                // Given
                List<ReelResponse> reels = Arrays.asList(createMockReelResponse(1L));
                when(applicationService.listReelsByCreator("user-123", 0, 20)).thenReturn(reels);

                // When & Then
                mockMvc.perform(get("/v1/media/reels")
                                .param("creatorId", "user-123"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(1));

                verify(applicationService).listReelsByCreator("user-123", 0, 20);
        }

        @Test
        @DisplayName("Should list reels by category")
        void shouldListReelsByCategory() throws Exception {
                // Given
                List<ReelResponse> reels = Arrays.asList(createMockReelResponse(1L));
                when(applicationService.listReelsByCategory("Education", 0, 20)).thenReturn(reels);

                // When & Then
                mockMvc.perform(get("/v1/media/reels")
                                .param("category", "Education"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray());

                verify(applicationService).listReelsByCategory("Education", 0, 20);
        }

        @Test
        @DisplayName("Should record view interaction")
        void shouldRecordViewInteraction() throws Exception {
                // When & Then
                mockMvc.perform(post("/v1/media/reels/1/interaction")
                                .param("type", "VIEW"))
                                .andExpect(status().isAccepted());

                verify(applicationService).recordInteraction(any());
        }

        @Test
        @DisplayName("Should record like interaction")
        void shouldRecordLikeInteraction() throws Exception {
                // When & Then
                mockMvc.perform(post("/v1/media/reels/1/interaction")
                                .param("type", "LIKE"))
                                .andExpect(status().isAccepted());

                verify(applicationService).recordInteraction(any());
        }

        @Test
        @DisplayName("Should record share interaction")
        void shouldRecordShareInteraction() throws Exception {
                // When & Then
                mockMvc.perform(post("/v1/media/reels/1/interaction")
                                .param("type", "SHARE"))
                                .andExpect(status().isAccepted());

                verify(applicationService).recordInteraction(any());
        }

        @Test
        @DisplayName("Should auto-generate demo reels")
        void shouldAutoGenerateDemoReels() throws Exception {
                // Given
                List<ReelResponse> reels = Arrays.asList(
                                createMockReelResponse(1L),
                                createMockReelResponse(2L));
                when(applicationService.autoGenerateReels(2)).thenReturn(reels);

                // When & Then
                mockMvc.perform(post("/v1/media/reels/autogen")
                                .param("count", "2"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(2));

                verify(applicationService).autoGenerateReels(2);
        }

        @Test
        @DisplayName("Should validate page parameter minimum")
        void shouldValidatePageParameterMinimum() throws Exception {
                // When & Then
                mockMvc.perform(get("/v1/media/reels")
                                .param("page", "-1"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should validate size parameter minimum")
        void shouldValidateSizeParameterMinimum() throws Exception {
                // When & Then
                mockMvc.perform(get("/v1/media/reels")
                                .param("size", "0"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should validate size parameter maximum")
        void shouldValidateSizeParameterMaximum() throws Exception {
                // When & Then
                mockMvc.perform(get("/v1/media/reels")
                                .param("size", "101"))
                                .andExpect(status().isBadRequest());
        }

        // Helper methods

        private ReelResponse createMockReelResponse(Long id) {
                return new ReelResponse(
                                id, // id
                                "user-123", // creatorId
                                "Test Reel", // title
                                "Test description", // description
                                "reel", // type
                                "https://cdn.example.com/media/" + id + ".mp4", // mediaUrl
                                "https://cdn.example.com/thumbs/" + id + ".jpg", // thumbnailUrl
                                Arrays.asList("tech", "coding"), // hashtags
                                Arrays.asList("tutorial"), // tags
                                Arrays.asList("Education"), // categoryBoxes
                                Instant.now(), // uploadTimestamp
                                60L, // duration
                                "seconds", // durationUnit
                                "en", // language
                                "PUBLIC", // visibility
                                "New York, USA", // location
                                0L, // views
                                0L, // likes
                                0L, // shares
                                0.0, // score
                                "READY" // status
                );
        }
}
