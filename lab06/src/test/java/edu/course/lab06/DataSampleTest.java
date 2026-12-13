package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {
    @Test
    void keepsAllFields() {
        DataSample sample = new DataSample("S-101", "кошка", "камера", 128, SampleStatus.READY);
        assertEquals("S-101", sample.getId());
        assertEquals("кошка", sample.getLabel());
        assertEquals("камера", sample.getSource());
        assertEquals(128, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
    }

    @Test
    void rejectsMissingId() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(" ", "cat", "camera", 8, SampleStatus.RAW));
    }

    @Test
    void rejectsMissingLabel() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", null, "camera", 8, SampleStatus.RAW));
    }

    @Test
    void rejectsBlankSource() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "", 8, SampleStatus.RAW));
    }

    @Test
    void rejectsNonPositiveCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera", 0, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera", -1, SampleStatus.READY));
    }

    @Test
    void rejectsMissingStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera", 8, null));
    }
}
