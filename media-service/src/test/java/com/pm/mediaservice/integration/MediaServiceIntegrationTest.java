package com.pm.mediaservice.integration;

import com.pm.mediaservice.application.dto.ReelResponse;
import com.pm.mediaservice.domain.model.ProcessingStatus;
import com.pm.mediaservice.domain.model.ReelAggregate;
import com.pm.mediaservice.domain.repository.IReelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Media Service
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Media Service Integration Tests")
class MediaServiceIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private IReelRepository reelRepository;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/media/reels";
        // Clean up database before each test for proper isolation
        reelRepository.deleteAll();
    }

    @Test
    @DisplayName("Should get reel by ID")
    void shouldGetReelById() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Integration Test Reel", "Test description",
                null, null, null, "en", "PUBLIC", null
        );
        reel.markAsReady("https://cdn.example.com/media/1.mp4",
                "https://cdn.example.com/thumbs/1.jpg", 60L);
        reel = reelRepository.save(reel);

        // When
        ResponseEntity<ReelResponse> response = restTemplate.getForEntity(
                baseUrl + "/" + reel.getId(),
                ReelResponse.class
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(reel.getId(), response.getBody().id());
        assertEquals("Integration Test Reel", response.getBody().title());
        assertEquals("user-123", response.getBody().creatorId());
    }

    @Test
    @DisplayName("Should return 404 for non-existent reel")
    void shouldReturn404ForNonExistentReel() {
        // When
        ResponseEntity<ReelResponse> response = restTemplate.getForEntity(
                baseUrl + "/999999",
                ReelResponse.class
        );

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("Should list all reels")
    void shouldListAllReels() {
        // Given
        ReelAggregate reel1 = ReelAggregate.createNew(
                "user-123", "Reel 1", null, null, null, null, null, null, null
        );
        ReelAggregate reel2 = ReelAggregate.createNew(
                "user-456", "Reel 2", null, null, null, null, null, null, null
        );
        reelRepository.saveAll(Arrays.asList(reel1, reel2));

        // When
        ResponseEntity<List<ReelResponse>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ReelResponse>>() {}
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
    }

    @Test
    @DisplayName("Should list reels with pagination")
    void shouldListReelsWithPagination() {
        // Given
        for (int i = 0; i < 25; i++) {
            ReelAggregate reel = ReelAggregate.createNew(
                    "user-" + i, "Reel " + i, null, null, null, null, null, null, null
            );
            reelRepository.save(reel);
        }

        // When
        ResponseEntity<List<ReelResponse>> response = restTemplate.exchange(
                baseUrl + "?page=0&size=10",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ReelResponse>>() {}
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10, response.getBody().size());
    }

    @Test
    @DisplayName("Should list reels by creator")
    void shouldListReelsByCreator() {
        // Given
        ReelAggregate reel1 = ReelAggregate.createNew(
                "user-123", "Reel 1", null, null, null, null, null, null, null
        );
        ReelAggregate reel2 = ReelAggregate.createNew(
                "user-123", "Reel 2", null, null, null, null, null, null, null
        );
        ReelAggregate reel3 = ReelAggregate.createNew(
                "user-456", "Reel 3", null, null, null, null, null, null, null
        );
        reelRepository.saveAll(Arrays.asList(reel1, reel2, reel3));

        // When
        ResponseEntity<List<ReelResponse>> response = restTemplate.exchange(
                baseUrl + "?creatorId=user-123",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ReelResponse>>() {}
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertTrue(response.getBody().stream().allMatch(r -> r.creatorId().equals("user-123")));
    }

    @Test
    @DisplayName("Should list reels by category")
    void shouldListReelsByCategory() {
        // Given
        ReelAggregate reel1 = ReelAggregate.createNew(
                "user-123", "Reel 1", null, null, null,
                Arrays.asList("Education"), null, null, null
        );
        ReelAggregate reel2 = ReelAggregate.createNew(
                "user-456", "Reel 2", null, null, null,
                Arrays.asList("Entertainment"), null, null, null
        );
        reelRepository.saveAll(Arrays.asList(reel1, reel2));

        // When
        ResponseEntity<List<ReelResponse>> response = restTemplate.exchange(
                baseUrl + "?category=Education",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ReelResponse>>() {}
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertTrue(response.getBody().get(0).categoryBoxes().contains("Education"));
    }

    @Test
    @DisplayName("Should record view interaction")
    void shouldRecordViewInteraction() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Test Reel", null, null, null, null, null, null, null
        );
        reel = reelRepository.save(reel);
        long initialViews = reel.getViews();

        // When
        ResponseEntity<Void> response = restTemplate.postForEntity(
                baseUrl + "/" + reel.getId() + "/interaction?type=VIEW",
                null,
                Void.class
        );

        // Then
        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());

        // Verify interaction was recorded
        ReelAggregate updatedReel = reelRepository.findById(reel.getId()).orElseThrow();
        assertEquals(initialViews + 1, updatedReel.getViews());
    }

    @Test
    @DisplayName("Should record like interaction")
    void shouldRecordLikeInteraction() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Test Reel", null, null, null, null, null, null, null
        );
        reel = reelRepository.save(reel);
        long initialLikes = reel.getLikes();

        // When
        ResponseEntity<Void> response = restTemplate.postForEntity(
                baseUrl + "/" + reel.getId() + "/interaction?type=LIKE",
                null,
                Void.class
        );

        // Then
        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());

        // Verify interaction was recorded
        ReelAggregate updatedReel = reelRepository.findById(reel.getId()).orElseThrow();
        assertEquals(initialLikes + 1, updatedReel.getLikes());
    }

    @Test
    @DisplayName("Should record share interaction")
    void shouldRecordShareInteraction() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Test Reel", null, null, null, null, null, null, null
        );
        reel = reelRepository.save(reel);
        long initialShares = reel.getShares();

        // When
        ResponseEntity<Void> response = restTemplate.postForEntity(
                baseUrl + "/" + reel.getId() + "/interaction?type=SHARE",
                null,
                Void.class
        );

        // Then
        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());

        // Verify interaction was recorded
        ReelAggregate updatedReel = reelRepository.findById(reel.getId()).orElseThrow();
        assertEquals(initialShares + 1, updatedReel.getShares());
    }

    @Test
    @DisplayName("Should auto-generate demo reels")
    void shouldAutoGenerateDemoReels() {
        // When
        ResponseEntity<List<ReelResponse>> response = restTemplate.exchange(
                baseUrl + "/autogen?count=5",
                HttpMethod.POST,
                null,
                new ParameterizedTypeReference<List<ReelResponse>>() {}
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(5, response.getBody().size());

        // Verify reels were persisted
        Page<ReelAggregate> reelsInDb = reelRepository.findAll(PageRequest.of(0, 10));
        assertEquals(5, reelsInDb.getContent().size());
    }

    @Test
    @DisplayName("Should validate pagination parameters")
    void shouldValidatePaginationParameters() {
        // When - invalid page (negative)
        ResponseEntity<String> response1 = restTemplate.getForEntity(
                baseUrl + "?page=-1",
                String.class
        );

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response1.getStatusCode());

        // When - invalid size (too large)
        ResponseEntity<String> response2 = restTemplate.getForEntity(
                baseUrl + "?size=101",
                String.class
        );

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response2.getStatusCode());
    }

    @Test
    @DisplayName("Should handle multiple interactions on same reel")
    void shouldHandleMultipleInteractionsOnSameReel() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Test Reel", null, null, null, null, null, null, null
        );
        reel = reelRepository.save(reel);

        // When - record multiple interactions
        restTemplate.postForEntity(
                baseUrl + "/" + reel.getId() + "/interaction?type=VIEW", null, Void.class);
        restTemplate.postForEntity(
                baseUrl + "/" + reel.getId() + "/interaction?type=VIEW", null, Void.class);
        restTemplate.postForEntity(
                baseUrl + "/" + reel.getId() + "/interaction?type=LIKE", null, Void.class);
        restTemplate.postForEntity(
                baseUrl + "/" + reel.getId() + "/interaction?type=SHARE", null, Void.class);

        // Then
        ReelAggregate updatedReel = reelRepository.findById(reel.getId()).orElseThrow();
        assertEquals(2, updatedReel.getViews());
        assertEquals(1, updatedReel.getLikes());
        assertEquals(1, updatedReel.getShares());
    }
}

