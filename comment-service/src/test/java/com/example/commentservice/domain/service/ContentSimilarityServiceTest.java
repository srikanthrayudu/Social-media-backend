package com.example.commentservice.domain.service;

import com.example.commentservice.domain.valueobject.Content;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for ContentSimilarityService using Rabin-Karp algorithm.
 *
 * Tests cover:
 * - Basic similarity detection
 * - Exact duplicates
 * - Partial similarity
 * - No similarity
 * - Edge cases (short text, special characters)
 * - Duplication checking against multiple contents
 */
@DisplayName("ContentSimilarityService - Rabin-Karp Algorithm Tests")
class ContentSimilarityServiceTest {

    private ContentSimilarityService service;

    @BeforeEach
    void setUp() {
        // Use default configuration: minMatchLength=10, threshold=0.7
        service = new ContentSimilarityService();
    }

    @Test
    @DisplayName("Should detect exact duplicate content")
    void testExactDuplicate() {
        // Arrange
        String text = "This is a test comment with some content";
        Content content1 = Content.of(text);
        Content content2 = Content.of(text);

        // Act
        ContentSimilarityService.SimilarityResult result =
            service.calculateSimilarity(content1, content2);

        // Assert
        assertTrue(result.isSimilar(), "Exact duplicates should be flagged as similar");
        assertTrue(result.getSimilarityScore() >= 0.9,
            "Exact duplicates should have high similarity score");
        assertFalse(result.getMatches().isEmpty(),
            "Should find matching substrings");

        System.out.println("Exact Duplicate Test: " + result);
    }

    @Test
    @DisplayName("Should detect high similarity with minor differences")
    void testHighSimilarity() {
        // Arrange
        Content content1 = Content.of("This is a great product! I highly recommend it to everyone.");
        Content content2 = Content.of("This is a great product! I highly recommend this to all.");

        // Act
        ContentSimilarityService.SimilarityResult result =
            service.calculateSimilarity(content1, content2);

        // Assert
        assertTrue(result.isSimilar(), "Highly similar content should be flagged");
        assertTrue(result.getSimilarityScore() >= 0.7,
            "Should meet the 70% similarity threshold");

        System.out.println("High Similarity Test: " + result);
        result.getMatches().forEach(match ->
            System.out.println("  Match: " + match)
        );
    }

    @Test
    @DisplayName("Should not flag completely different content")
    void testNoDuplication() {
        // Arrange
        Content content1 = Content.of("I love this amazing product!");
        Content content2 = Content.of("The weather today is terrible and rainy.");

        // Act
        ContentSimilarityService.SimilarityResult result =
            service.calculateSimilarity(content1, content2);

        // Assert
        assertFalse(result.isSimilar(), "Completely different content should not be flagged");
        assertTrue(result.getSimilarityScore() < 0.5,
            "Different content should have low similarity score");

        System.out.println("No Duplication Test: " + result);
    }

    @Test
    @DisplayName("Should detect spam-like repetitive content")
    void testSpamDetection() {
        // Arrange - typical spam pattern with repeated text
        Content content1 = Content.of("Buy now! Amazing offer! Buy now! Limited time! Buy now!");
        Content content2 = Content.of("Buy now! Great deal! Buy now! Don't miss out! Buy now!");

        // Act
        ContentSimilarityService.SimilarityResult result =
            service.calculateSimilarity(content1, content2);

        // Assert
        assertTrue(result.isSimilar(), "Spam-like content should be detected");
        assertTrue(result.getMatchCount() > 0, "Should find repeated patterns");

        System.out.println("Spam Detection Test: " + result);
        System.out.println("  Total matched characters: " +
            result.getTotalMatchedCharacters());
    }

    @Test
    @DisplayName("Should handle content with different lengths")
    void testDifferentLengths() {
        // Arrange
        Content content1 = Content.of("Short text here");
        Content content2 = Content.of(
            "This is a much longer piece of text that contains " +
            "the short text here embedded within it along with many other words"
        );

        // Act
        ContentSimilarityService.SimilarityResult result =
            service.calculateSimilarity(content1, content2);

        // Assert
        assertNotNull(result);
        System.out.println("Different Lengths Test: " + result);
    }

    @Test
    @DisplayName("Should detect duplication in a list of existing comments")
    void testDuplicationCheck() {
        // Arrange
        Content newComment = Content.of(
            "This product is absolutely amazing and I highly recommend it!"
        );

        List<Content> existingComments = Arrays.asList(
            Content.of("Great service, very satisfied with my purchase."),
            Content.of("This product is absolutely amazing and I recommend it to everyone!"),
            Content.of("Fast shipping and good quality product."),
            Content.of("Could be better, but overall acceptable.")
        );

        // Act
        ContentSimilarityService.DuplicationCheck check =
            service.checkForDuplication(newComment, existingComments);

        // Assert
        assertTrue(check.isDuplicate(), "Should detect duplication");
        assertEquals(1, check.getSimilarCount(),
            "Should find one similar comment");
        assertEquals(1, check.getSimilarMatches().get(0).getContentIndex(),
            "Should match the second comment (index 1)");

        System.out.println("Duplication Check Test: " + check);
        check.getSimilarMatches().forEach(match ->
            System.out.println("  Similar to comment at index: " +
                match.getContentIndex() + " - " + match.getResult())
        );
    }

    @Test
    @DisplayName("Should not flag duplication when list is empty")
    void testEmptyList() {
        // Arrange
        Content newComment = Content.of("This is a unique comment");
        List<Content> existingComments = Arrays.asList();

        // Act
        ContentSimilarityService.DuplicationCheck check =
            service.checkForDuplication(newComment, existingComments);

        // Assert
        assertFalse(check.isDuplicate(), "Empty list should not flag duplication");
        assertEquals(0, check.getSimilarCount());
    }

    @Test
    @DisplayName("Should handle content with special characters")
    void testSpecialCharacters() {
        // Arrange
        Content content1 = Content.of("Hello! How are you? I'm doing great! #happy");
        Content content2 = Content.of("Hello! How are you? I'm doing fine! #excited");

        // Act
        ContentSimilarityService.SimilarityResult result =
            service.calculateSimilarity(content1, content2);

        // Assert
        assertNotNull(result);
        System.out.println("Special Characters Test: " + result);
    }

    @Test
    @DisplayName("Should handle very short content below minimum match length")
    void testShortContent() {
        // Arrange
        Content content1 = Content.of("Hi there");
        Content content2 = Content.of("Hey there");

        // Act
        ContentSimilarityService.SimilarityResult result =
            service.calculateSimilarity(content1, content2);

        // Assert
        assertNotNull(result);
        assertFalse(result.isSimilar(),
            "Very short content should not be flagged even if partially similar");
        System.out.println("Short Content Test: " + result);
    }

    @Test
    @DisplayName("Should use custom configuration correctly")
    void testCustomConfiguration() {
        // Arrange - more strict configuration
        ContentSimilarityService strictService = new ContentSimilarityService(5, 0.9);

        Content content1 = Content.of("This is a test comment");
        Content content2 = Content.of("This is a test message");

        // Act
        ContentSimilarityService.SimilarityResult result =
            strictService.calculateSimilarity(content1, content2);

        // Assert
        assertNotNull(result);
        System.out.println("Custom Configuration Test: " + result);
        System.out.println("  Similarity score: " +
            String.format("%.2f%%", result.getSimilarityScore() * 100));
    }

    @Test
    @DisplayName("Should handle case-insensitive matching")
    void testCaseInsensitive() {
        // Arrange
        Content content1 = Content.of("THIS IS A TEST COMMENT IN UPPERCASE");
        Content content2 = Content.of("this is a test comment in lowercase");

        // Act
        ContentSimilarityService.SimilarityResult result =
            service.calculateSimilarity(content1, content2);

        // Assert
        assertTrue(result.isSimilar(), "Should detect similarity regardless of case");
        assertTrue(result.getSimilarityScore() >= 0.9,
            "Case differences should not affect similarity score");

        System.out.println("Case Insensitive Test: " + result);
    }

    @Test
    @DisplayName("Should throw exception for null content")
    void testNullContent() {
        // Arrange
        Content validContent = Content.of("Valid content");

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> service.calculateSimilarity(null, validContent),
            "Should throw exception for null content"
        );

        assertThrows(IllegalArgumentException.class,
            () -> service.calculateSimilarity(validContent, null),
            "Should throw exception for null content"
        );
    }

    @Test
    @DisplayName("Should validate configuration parameters")
    void testInvalidConfiguration() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> new ContentSimilarityService(2, 0.7),
            "Should throw exception for minimum match length < 3"
        );

        assertThrows(IllegalArgumentException.class,
            () -> new ContentSimilarityService(10, -0.1),
            "Should throw exception for negative threshold"
        );

        assertThrows(IllegalArgumentException.class,
            () -> new ContentSimilarityService(10, 1.5),
            "Should throw exception for threshold > 1.0"
        );
    }

    @Test
    @DisplayName("Should find multiple similar comments in duplication check")
    void testMultipleDuplicates() {
        // Arrange
        Content newComment = Content.of("Great product, highly recommended!");

        List<Content> existingComments = Arrays.asList(
            Content.of("Great product, highly recommended for everyone!"),
            Content.of("Terrible experience, would not recommend."),
            Content.of("Great product, I highly recommend this one!")
        );

        // Act
        ContentSimilarityService.DuplicationCheck check =
            service.checkForDuplication(newComment, existingComments);

        // Assert
        assertTrue(check.isDuplicate());
        assertTrue(check.getSimilarCount() >= 1,
            "Should find at least one duplicate");
        assertTrue(check.getMaxSimilarity() >= 0.7,
            "Max similarity should meet threshold");

        System.out.println("Multiple Duplicates Test: " + check);
    }
}

