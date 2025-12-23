package com.example.commentservice.domain.service;

import com.example.commentservice.domain.valueobject.Content;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for KeywordDetectionService.
 * Tests the KMP algorithm implementation.
 */
class KeywordDetectionServiceTest {

    private KeywordDetectionService service;

    @BeforeEach
    void setUp() {
        Set<String> keywords = new HashSet<>(Arrays.asList("spam", "scam", "inappropriate"));
        service = new KeywordDetectionService(keywords);
    }

    @Test
    void shouldDetectSingleKeyword() {
        Content content = Content.of("This is a spam message");

        KeywordDetectionService.DetectionResult result = service.detectKeywords(content);

        assertTrue(result.hasKeywords());
        assertEquals(1, result.getDetectedKeywords().size());
        assertTrue(result.getUniqueKeywords().contains("spam"));
    }

    @Test
    void shouldDetectMultipleKeywords() {
        Content content = Content.of("This spam and scam message is inappropriate");

        KeywordDetectionService.DetectionResult result = service.detectKeywords(content);

        assertTrue(result.hasKeywords());
        assertEquals(3, result.getDetectedKeywords().size());
        assertTrue(result.getUniqueKeywords().contains("spam"));
        assertTrue(result.getUniqueKeywords().contains("scam"));
        assertTrue(result.getUniqueKeywords().contains("inappropriate"));
    }

    @Test
    void shouldDetectMultipleOccurrences() {
        Content content = Content.of("spam spam spam");

        KeywordDetectionService.DetectionResult result = service.detectKeywords(content);

        assertTrue(result.hasKeywords());
        assertEquals(1, result.getDetectedKeywords().size());

        KeywordDetectionService.DetectedKeyword detected = result.getDetectedKeywords().get(0);
        assertEquals("spam", detected.getKeyword());
        assertEquals(3, detected.getOccurrenceCount());
        assertEquals(3, result.getTotalOccurrences());
    }

    @Test
    void shouldFindCorrectPositions() {
        Content content = Content.of("spam is bad, spam is terrible");

        KeywordDetectionService.DetectionResult result = service.detectKeywords(content);

        KeywordDetectionService.DetectedKeyword detected = result.getDetectedKeywords().get(0);
        List<Integer> positions = detected.getPositions();

        assertEquals(2, positions.size());
        assertEquals(0, positions.get(0)); // First "spam" at position 0
        assertEquals(13, positions.get(1)); // Second "spam" at position 13
    }

    @Test
    void shouldNotDetectKeywordsInCleanContent() {
        Content content = Content.of("This is a perfectly clean comment");

        KeywordDetectionService.DetectionResult result = service.detectKeywords(content);

        assertFalse(result.hasKeywords());
        assertEquals(0, result.getDetectedKeywords().size());
        assertEquals(0, result.getTotalOccurrences());
    }

    @Test
    void shouldBeCaseInsensitiveByDefault() {
        Content content = Content.of("This is SPAM and Scam");

        KeywordDetectionService.DetectionResult result = service.detectKeywords(content);

        assertTrue(result.hasKeywords());
        assertEquals(2, result.getDetectedKeywords().size());
    }

    @Test
    void shouldHandleOverlappingPatterns() {
        Set<String> keywords = new HashSet<>(Arrays.asList("abab", "ab"));
        KeywordDetectionService customService = new KeywordDetectionService(keywords);

        Content content = Content.of("ababab");
        KeywordDetectionService.DetectionResult result = customService.detectKeywords(content);

        assertTrue(result.hasKeywords());
        assertTrue(result.getUniqueKeywords().contains("ab"));
        assertTrue(result.getUniqueKeywords().contains("abab"));
    }

    @Test
    void shouldHandleEmptyKeywordSet() {
        KeywordDetectionService emptyService = new KeywordDetectionService(new HashSet<>());
        Content content = Content.of("Any content here");

        KeywordDetectionService.DetectionResult result = emptyService.detectKeywords(content);

        assertFalse(result.hasKeywords());
    }

    @Test
    void shouldHandleKMPFailureFunction() {
        // Test KMP algorithm with a pattern that has repeating prefixes
        Set<String> keywords = new HashSet<>(Arrays.asList("ababaca"));
        KeywordDetectionService kmpService = new KeywordDetectionService(keywords);

        Content content = Content.of("ababababaca");
        KeywordDetectionService.DetectionResult result = kmpService.detectKeywords(content);

        assertTrue(result.hasKeywords());
        assertEquals(1, result.getDetectedKeywords().size());
    }

    @Test
    void shouldHandleCaseSensitiveMatching() {
        Set<String> keywords = new HashSet<>(Arrays.asList("Spam"));
        KeywordDetectionService caseSensitiveService = new KeywordDetectionService(keywords, true);

        Content lowercase = Content.of("This is spam");
        Content mixedcase = Content.of("This is Spam");

        assertFalse(caseSensitiveService.detectKeywords(lowercase).hasKeywords());
        assertTrue(caseSensitiveService.detectKeywords(mixedcase).hasKeywords());
    }
}

