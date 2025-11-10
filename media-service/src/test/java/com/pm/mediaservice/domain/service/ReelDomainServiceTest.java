package com.pm.mediaservice.domain.service;

import com.pm.mediaservice.domain.model.ReelAggregate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ReelDomainService
 */
@DisplayName("ReelDomainService Tests")
class ReelDomainServiceTest {

    private ReelDomainService domainService;

    @BeforeEach
    void setUp() {
        domainService = new ReelDomainService();
    }

    @Test
    @DisplayName("Should calculate engagement score")
    void shouldCalculateEngagementScore() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Test Reel", null, null, null, null, null, null, null
        );
        reel.recordView();
        reel.recordView();
        reel.recordView();
        reel.recordLike();
        reel.recordShare();

        // When
        double score = domainService.calculateEngagementScore(reel);

        // Then
        assertTrue(score > 0);
        // Engagement score = (views * 1 + likes * 5 + shares * 10)
        // = (3 * 1 + 1 * 5 + 1 * 10) = 18
        assertEquals(18.0, score, 0.01);
    }

    @Test
    @DisplayName("Should handle zero views in engagement calculation")
    void shouldHandleZeroViewsInEngagementCalculation() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Test Reel", null, null, null, null, null, null, null
        );

        // When
        double score = domainService.calculateEngagementScore(reel);

        // Then
        assertEquals(0.0, score);
    }

    @Test
    @DisplayName("Should calculate score with only views")
    void shouldCalculateScoreWithOnlyViews() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Test Reel", null, null, null, null, null, null, null
        );
        reel.recordView();
        reel.recordView();

        // When
        double score = domainService.calculateEngagementScore(reel);

        // Then
        assertEquals(2.0, score, 0.01);
    }

    @Test
    @DisplayName("Should validate reel is ready for publishing")
    void shouldValidateReelIsReadyForPublishing() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Test Reel", null, null, null, null, null, null, null
        );
        reel.markAsReady("https://cdn.example.com/video.mp4", "https://cdn.example.com/thumb.jpg", 60);

        // When
        boolean isValid = domainService.isValidForPublishing(reel);

        // Then
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Should invalidate reel without media URL")
    void shouldInvalidateReelWithoutMediaUrl() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Test Reel", null, null, null, null, null, null, null
        );

        // When
        boolean isValid = domainService.isValidForPublishing(reel);

        // Then
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should invalidate reel with zero duration")
    void shouldInvalidateReelWithZeroDuration() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Test Reel", null, null, null, null, null, null, null
        );
        reel.markAsReady("https://cdn.example.com/video.mp4", "https://cdn.example.com/thumb.jpg", 0);

        // When
        boolean isValid = domainService.isValidForPublishing(reel);

        // Then
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should calculate high score for viral content")
    void shouldCalculateHighScoreForViralContent() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Viral Reel", null, null, null, null, null, null, null
        );
        // Simulate viral content
        for (int i = 0; i < 1000; i++) reel.recordView();
        for (int i = 0; i < 100; i++) reel.recordLike();
        for (int i = 0; i < 50; i++) reel.recordShare();

        // When
        double score = domainService.calculateEngagementScore(reel);

        // Then
        // Score = 1000*1 + 100*5 + 50*10 = 1000 + 500 + 500 = 2000
        assertEquals(2000.0, score, 0.01);
        assertTrue(score > 1000);
    }
}

