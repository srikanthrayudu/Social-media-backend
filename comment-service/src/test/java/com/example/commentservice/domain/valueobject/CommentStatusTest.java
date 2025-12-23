package com.example.commentservice.domain.valueobject;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for CommentStatus value object.
 */
@DisplayName("CommentStatus Value Object Tests")
class CommentStatusTest {

    @Test
    @DisplayName("Should create ACTIVE status")
    void testActiveStatus() {
        CommentStatus status = CommentStatus.ACTIVE;

        assertEquals("ACTIVE", status.getValue());
        assertTrue(status.isVisible());
        assertTrue(status.canBeEdited());
        assertTrue(status.canBeDeleted());
        assertFalse(status.isTerminal());
    }

    @Test
    @DisplayName("Should create EDITED status")
    void testEditedStatus() {
        CommentStatus status = CommentStatus.EDITED;

        assertEquals("EDITED", status.getValue());
        assertTrue(status.isVisible());
        assertTrue(status.canBeEdited());
        assertTrue(status.canBeDeleted());
        assertFalse(status.isTerminal());
    }

    @Test
    @DisplayName("Should create FLAGGED status")
    void testFlaggedStatus() {
        CommentStatus status = CommentStatus.FLAGGED;

        assertEquals("FLAGGED", status.getValue());
        assertFalse(status.isVisible());
        assertTrue(status.canBeEdited());
        assertTrue(status.canBeDeleted());
        assertFalse(status.isTerminal());
    }

    @Test
    @DisplayName("Should create DELETED status")
    void testDeletedStatus() {
        CommentStatus status = CommentStatus.DELETED;

        assertEquals("DELETED", status.getValue());
        assertFalse(status.isVisible());
        assertFalse(status.canBeEdited());
        assertFalse(status.canBeDeleted());
        assertTrue(status.isTerminal());
    }

    @Test
    @DisplayName("Should create status from string value")
    void testFromString() {
        assertEquals(CommentStatus.ACTIVE, CommentStatus.of("ACTIVE"));
        assertEquals(CommentStatus.ACTIVE, CommentStatus.of("active"));
        assertEquals(CommentStatus.EDITED, CommentStatus.of("EDITED"));
        assertEquals(CommentStatus.FLAGGED, CommentStatus.of("FLAGGED"));
        assertEquals(CommentStatus.DELETED, CommentStatus.of("DELETED"));
    }

    @Test
    @DisplayName("Should throw exception for null value")
    void testNullValue() {
        assertThrows(IllegalArgumentException.class,
            () -> CommentStatus.of(null),
            "Should throw exception for null value"
        );
    }

    @Test
    @DisplayName("Should throw exception for unknown status")
    void testUnknownStatus() {
        assertThrows(IllegalArgumentException.class,
            () -> CommentStatus.of("UNKNOWN"),
            "Should throw exception for unknown status"
        );
    }

    @Test
    @DisplayName("Should implement equals correctly")
    void testEquals() {
        CommentStatus status1 = CommentStatus.ACTIVE;
        CommentStatus status2 = CommentStatus.of("ACTIVE");
        CommentStatus status3 = CommentStatus.DELETED;

        assertEquals(status1, status2);
        assertNotEquals(status1, status3);
        assertNotEquals(status1, null);
        assertNotEquals(status1, "ACTIVE");
    }

    @Test
    @DisplayName("Should implement hashCode correctly")
    void testHashCode() {
        CommentStatus status1 = CommentStatus.ACTIVE;
        CommentStatus status2 = CommentStatus.of("ACTIVE");

        assertEquals(status1.hashCode(), status2.hashCode());
    }

    @Test
    @DisplayName("Should implement toString correctly")
    void testToString() {
        assertEquals("ACTIVE", CommentStatus.ACTIVE.toString());
        assertEquals("EDITED", CommentStatus.EDITED.toString());
        assertEquals("FLAGGED", CommentStatus.FLAGGED.toString());
        assertEquals("DELETED", CommentStatus.DELETED.toString());
    }

    @Test
    @DisplayName("Should validate visibility rules")
    void testVisibilityRules() {
        assertTrue(CommentStatus.ACTIVE.isVisible(), "ACTIVE should be visible");
        assertTrue(CommentStatus.EDITED.isVisible(), "EDITED should be visible");
        assertFalse(CommentStatus.FLAGGED.isVisible(), "FLAGGED should not be visible");
        assertFalse(CommentStatus.DELETED.isVisible(), "DELETED should not be visible");
    }

    @Test
    @DisplayName("Should validate editability rules")
    void testEditabilityRules() {
        assertTrue(CommentStatus.ACTIVE.canBeEdited(), "ACTIVE can be edited");
        assertTrue(CommentStatus.EDITED.canBeEdited(), "EDITED can be edited");
        assertTrue(CommentStatus.FLAGGED.canBeEdited(), "FLAGGED can be edited");
        assertFalse(CommentStatus.DELETED.canBeEdited(), "DELETED cannot be edited");
    }

    @Test
    @DisplayName("Should validate deletion rules")
    void testDeletionRules() {
        assertTrue(CommentStatus.ACTIVE.canBeDeleted(), "ACTIVE can be deleted");
        assertTrue(CommentStatus.EDITED.canBeDeleted(), "EDITED can be deleted");
        assertTrue(CommentStatus.FLAGGED.canBeDeleted(), "FLAGGED can be deleted");
        assertFalse(CommentStatus.DELETED.canBeDeleted(), "DELETED cannot be deleted again");
    }

    @Test
    @DisplayName("Should validate terminal state rules")
    void testTerminalStateRules() {
        assertFalse(CommentStatus.ACTIVE.isTerminal(), "ACTIVE is not terminal");
        assertFalse(CommentStatus.EDITED.isTerminal(), "EDITED is not terminal");
        assertFalse(CommentStatus.FLAGGED.isTerminal(), "FLAGGED is not terminal");
        assertTrue(CommentStatus.DELETED.isTerminal(), "DELETED is terminal");
    }
}

