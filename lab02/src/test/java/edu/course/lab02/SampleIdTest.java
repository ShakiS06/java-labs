package edu.course.lab02;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SampleIdTest {

    @Test
    void sameTextGivesEqualIdentifiers() {
        SampleId first = new SampleId("S-101");
        SampleId second = new SampleId("S-101");
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void differentTextsGiveDifferentIdentifiers() {
        assertNotEquals(new SampleId("S-101"), new SampleId("S-102"));
    }

    @Test
    void rejectsNullValue() {
        assertThrows(IllegalArgumentException.class, () -> new SampleId(null));
    }

    @Test
    void rejectsBlankValue() {
        assertThrows(IllegalArgumentException.class, () -> new SampleId("  "));
    }
}
