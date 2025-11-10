package com.pm.mediaservice.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ReelAggregate domain model
 */
@DisplayName("ReelAggregate Domain Model Tests")
class ReelAggregateTest {

    @Test
    @DisplayName("Should create new reel with valid data")
    void shouldCreateNewReelWithValidData() {
        // Given
        String creatorId = "user-123";
        String title = "Amazing Reel";
        String description = "Test description";
        List<String> hashtags = Arrays.asList("tech", "coding");
        List<String> tags = Arrays.asList("tutorial", "java");
        List<String> categories = Arrays.asList("Education");
        String language = "en";
        String visibility = "PUBLIC";
        String location = "New York, USA";

        // When
        ReelAggregate reel = ReelAggregate.createNew(
                creatorId, title, description, hashtags, tags, categories,
                language, visibility, location
        );

        // Then
        assertNotNull(reel);
        assertEquals(ProcessingStatus.UPLOADING, reel.getStatus());
        assertNotNull(reel.getUploadTimestamp());
        assertEquals(creatorId, reel.getCreatorId());
        assertEquals(title, reel.getTitle());
    }

    @Test
    @DisplayName("Should throw exception when creator ID is null")
    void shouldThrowExceptionWhenCreatorIdIsNull() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                ReelAggregate.createNew(null, "Title", "Description", null, null, null, null, null, null)
        );
    }

    @Test
    @DisplayName("Should throw exception when creator ID is blank")
    void shouldThrowExceptionWhenCreatorIdIsBlank() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                ReelAggregate.createNew("  ", "Title", "Description", null, null, null, null, null, null)
        );
    }

    @Test
    @DisplayName("Should throw exception when title is null")
    void shouldThrowExceptionWhenTitleIsNull() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                ReelAggregate.createNew("user-123", null, "Description", null, null, null, null, null, null)
        );
    }

    @Test
    @DisplayName("Should throw exception when title is blank")
    void shouldThrowExceptionWhenTitleIsBlank() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                ReelAggregate.createNew("user-123", "  ", "Description", null, null, null, null, null, null)
        );
    }

    @Test
    @DisplayName("Should create reel with null optional fields")
    void shouldCreateReelWithNullOptionalFields() {
        // When
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Title", null, null, null, null, null, null, null
        );

        // Then
        assertNotNull(reel);
        assertEquals(ProcessingStatus.UPLOADING, reel.getStatus());
    }

    @Test
    @DisplayName("Should create reel with empty collections")
    void shouldCreateReelWithEmptyCollections() {
        // When
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Title", "Description",
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(),
                null, null, null
        );

        // Then
        assertNotNull(reel);
        assertEquals(ProcessingStatus.UPLOADING, reel.getStatus());
    }

    @Test
    @DisplayName("Should mark reel as ready with media URLs")
    void shouldMarkReelAsReadyWithMediaUrls() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Title", "Description", null, null, null, null, null, null
        );
        String mediaUrl = "https://cdn.example.com/media/123.mp4";
        String thumbnailUrl = "https://cdn.example.com/thumbs/123.jpg";
        long duration = 60L;

        // When
        reel.markAsReady(mediaUrl, thumbnailUrl, duration);

        // Then
        assertEquals(ProcessingStatus.READY, reel.getStatus());
        assertEquals(mediaUrl, reel.getMediaUrl());
        assertEquals(thumbnailUrl, reel.getThumbnailUrl());
        assertEquals(duration, reel.getDuration());
    }

    @Test
    @DisplayName("Should throw exception when marking non-uploading reel as ready")
    void shouldThrowExceptionWhenMarkingNonUploadingReelAsReady() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Title", "Description", null, null, null, null, null, null
        );
        reel.markAsReady("url", "thumb", 60);

        // When & Then
        assertThrows(IllegalStateException.class, () ->
                reel.markAsReady("url2", "thumb2", 60)
        );
    }

    @Test
    @DisplayName("Should mark reel as failed")
    void shouldMarkReelAsFailed() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Title", "Description", null, null, null, null, null, null
        );

        // When
        reel.markAsFailed();

        // Then
        assertEquals(ProcessingStatus.FAILED, reel.getStatus());
    }

    @Test
    @DisplayName("Should record view interaction")
    void shouldRecordViewInteraction() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Title", "Description", null, null, null, null, null, null
        );
        long initialViews = reel.getViews();

        // When
        reel.recordView();

        // Then
        assertEquals(initialViews + 1, reel.getViews());
    }

    @Test
    @DisplayName("Should record like interaction")
    void shouldRecordLikeInteraction() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Title", "Description", null, null, null, null, null, null
        );
        long initialLikes = reel.getLikes();

        // When
        reel.recordLike();

        // Then
        assertEquals(initialLikes + 1, reel.getLikes());
    }

    @Test
    @DisplayName("Should record share interaction")
    void shouldRecordShareInteraction() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Title", "Description", null, null, null, null, null, null
        );
        long initialShares = reel.getShares();

        // When
        reel.recordShare();

        // Then
        assertEquals(initialShares + 1, reel.getShares());
    }

    @Test
    @DisplayName("Should update score")
    void shouldUpdateScore() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Title", "Description", null, null, null, null, null, null
        );
        double newScore = 95.5;

        // When
        reel.updateScore(newScore);

        // Then
        assertEquals(newScore, reel.getScore());
    }

    @Test
    @DisplayName("Should record multiple interactions")
    void shouldRecordMultipleInteractions() {
        // Given
        ReelAggregate reel = ReelAggregate.createNew(
                "user-123", "Title", "Description", null, null, null, null, null, null
        );

        // When
        reel.recordView();
        reel.recordView();
        reel.recordView();
        reel.recordLike();
        reel.recordLike();
        reel.recordShare();

        // Then
        assertEquals(3, reel.getViews());
        assertEquals(2, reel.getLikes());
        assertEquals(1, reel.getShares());
    }
}

