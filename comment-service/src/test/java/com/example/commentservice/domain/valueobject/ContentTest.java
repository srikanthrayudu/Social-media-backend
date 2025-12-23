package com.example.commentservice.domain.valueobject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Content value object.
 * Tests domain invariants and business rules.
 */
class ContentTest {

    @Test
    void shouldCreateValidContent() {
        String text = "This is a valid comment";
        Content content = Content.of(text);

        assertNotNull(content);
        assertEquals(text, content.getText());
    }

    @Test
    void shouldTrimWhitespace() {
        String text = "  Content with spaces  ";
        Content content = Content.of(text);

        assertEquals("Content with spaces", content.getText());
    }

    @Test
    void shouldRejectNullContent() {
        assertThrows(IllegalArgumentException.class, () -> Content.of(null));
    }

    @Test
    void shouldRejectEmptyContent() {
        assertThrows(IllegalArgumentException.class, () -> Content.of(""));
    }

    @Test
    void shouldRejectWhitespaceOnlyContent() {
        assertThrows(IllegalArgumentException.class, () -> Content.of("   "));
    }

    @Test
    void shouldRejectContentExceedingMaxLength() {
        String longText = "a".repeat(5001);
        assertThrows(IllegalArgumentException.class, () -> Content.of(longText));
    }

    @Test
    void shouldAcceptContentAtMaxLength() {
        String maxLengthText = "a".repeat(5000);
        Content content = Content.of(maxLengthText);

        assertNotNull(content);
        assertEquals(5000, content.length());
    }

    @Test
    void shouldReturnCorrectLength() {
        Content content = Content.of("Hello");
        assertEquals(5, content.length());
    }

    @Test
    void shouldImplementValueEquality() {
        Content content1 = Content.of("Same text");
        Content content2 = Content.of("Same text");
        Content content3 = Content.of("Different text");

        assertEquals(content1, content2);
        assertNotEquals(content1, content3);
        assertEquals(content1.hashCode(), content2.hashCode());
    }
}

