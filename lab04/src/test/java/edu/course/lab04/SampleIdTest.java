package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleIdTest {
    @Test
    void equalityIsReflexive() {
        SampleId id = new SampleId("images", 7);
        assertTrue(id.equals(id));
    }

    @Test
    void equalityIsSymmetricAndUsesStringContents() {
        SampleId a = new SampleId("images", 7);
        SampleId b = new SampleId(new String("images"), 7);
        assertNotSame(a, b);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equalityIsTransitive() {
        SampleId a = new SampleId("images", 7);
        SampleId b = new SampleId("images", 7);
        SampleId c = new SampleId("images", 7);
        assertEquals(a, b);
        assertEquals(b, c);
        assertEquals(a, c);
    }

    @Test
    void datasetNameMatters() {
        assertNotEquals(new SampleId("train", 1), new SampleId("test", 1));
    }

    @Test
    void observationNumberMatters() {
        assertNotEquals(new SampleId("train", 1), new SampleId("train", 2));
    }

    @Test
    void doesNotEqualNullOrOtherType() {
        SampleId id = new SampleId("images", 7);
        assertFalse(id.equals(null));
        assertFalse(id.equals("images#7"));
    }

    @Test
    void acceptsZeroAndKeepsBothFields() {
        SampleId id = new SampleId("images", 0);
        assertEquals("images", id.getDatasetName());
        assertEquals(0, id.getNumber());
        assertEquals("images#0", id.toString());
    }

    @Test
    void rejectsMissingName() {
        assertThrows(IllegalArgumentException.class, () -> new SampleId(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new SampleId("  ", 1));
    }

    @Test
    void rejectsNegativeNumber() {
        assertThrows(IllegalArgumentException.class, () -> new SampleId("images", -1));
    }
}
