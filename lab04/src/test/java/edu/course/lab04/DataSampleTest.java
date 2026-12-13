package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {
    @Test
    void sampleKeepsItsOwnCopyOfFeatures() {
        double[] input = {2, 4, 6};
        DataSample sample = new DataSample("cat", input);
        input[0] = 100;
        sample.getFeatures()[1] = -1;
        assertEquals("cat", sample.getLabel());
        assertArrayEquals(new double[]{2, 4, 6}, sample.getFeatures());
    }

    @Test
    void rejectsMissingLabel() {
        assertThrows(IllegalArgumentException.class, () -> new DataSample(null, new double[]{1}));
        assertThrows(IllegalArgumentException.class, () -> new DataSample(" ", new double[]{1}));
    }

    @Test
    void rejectsMissingFeatures() {
        assertThrows(IllegalArgumentException.class, () -> new DataSample("cat", null));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("cat", new double[0]));
    }

    @Test
    void rejectsNonFiniteFeatures() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("cat", new double[]{1, Double.NaN}));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("cat", new double[]{Double.POSITIVE_INFINITY}));
    }
}
