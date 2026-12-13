package edu.course.lab02;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {
    private static final double EPS = 1e-9;

    private DataSample sampleWith(double[] features) {
        return new DataSample("S-101", "cat", SampleStatus.RAW, features);
    }

    @Test
    void createsValidObservation() {
        DataSample sample = sampleWith(new double[]{2, 4, 6});

        assertEquals("S-101", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals(SampleStatus.RAW, sample.getStatus());
        assertFalse(sample.isReady());
        assertArrayEquals(new double[]{2, 4, 6}, sample.getFeatures(), EPS);
    }

    @Test
    void rejectsNullId() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(null, "cat", SampleStatus.RAW, new double[]{1}));
    }

    @Test
    void rejectsEmptyId() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("", "cat", SampleStatus.RAW, new double[]{1}));
    }

    @Test
    void rejectsSpacesInPlaceOfId() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("   ", "cat", SampleStatus.RAW, new double[]{1}));
    }

    @Test
    void rejectsNullLabel() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-101", null, SampleStatus.RAW, new double[]{1}));
    }

    @Test
    void rejectsEmptyLabel() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-101", "", SampleStatus.RAW, new double[]{1}));
    }

    @Test
    void rejectsBlankLabel() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-101", "  ", SampleStatus.RAW, new double[]{1}));
    }

    @Test
    void rejectsNullInitialStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-101", "cat", null, new double[]{1}));
    }

    @Test
    void rejectsNullFeatures() {
        assertThrows(IllegalArgumentException.class, () -> sampleWith(null));
    }

    @Test
    void rejectsEmptyFeatures() {
        assertThrows(IllegalArgumentException.class, () -> sampleWith(new double[0]));
    }

    @Test
    void rejectsNaN() {
        assertThrows(IllegalArgumentException.class,
                () -> sampleWith(new double[]{1, Double.NaN}));
    }

    @Test
    void rejectsInfiniteFeature() {
        assertThrows(IllegalArgumentException.class,
                () -> sampleWith(new double[]{Double.POSITIVE_INFINITY}));
    }

    @Test
    void becomesReadyAfterStatusChange() {
        DataSample sample = sampleWith(new double[]{2, 4, 6});
        sample.changeStatus(SampleStatus.READY);
        assertEquals(SampleStatus.READY, sample.getStatus());
        assertTrue(sample.isReady());
    }

    @Test
    void rejectedSampleIsNotReady() {
        DataSample sample = new DataSample("S-101", "cat", SampleStatus.READY, new double[]{1});
        sample.changeStatus(SampleStatus.REJECTED);
        assertFalse(sample.isReady());
    }

    @Test
    void invalidStatusChangePreservesPreviousStatus() {
        DataSample sample = sampleWith(new double[]{1});
        assertThrows(IllegalArgumentException.class, () -> sample.changeStatus(null));
        assertEquals(SampleStatus.RAW, sample.getStatus());
    }

    @Test
    void constructorCopiesInputArray() {
        double[] input = {2, 4, 6};
        DataSample sample = sampleWith(input);

        input[0] = 100;

        assertArrayEquals(new double[]{2, 4, 6}, sample.getFeatures(), EPS);
    }

    @Test
    void getterReturnsACopy() {
        DataSample sample = sampleWith(new double[]{2, 4, 6});

        double[] copy = sample.getFeatures();
        copy[1] = -100;

        assertArrayEquals(new double[]{2, 4, 6}, sample.getFeatures(), EPS);
    }

    @Test
    void calculatesFractionalMean() {
        DataSample sample = sampleWith(new double[]{1, 2, 3, 4});
        assertEquals(2.5, sample.averageFeatures(), EPS);
    }

    @Test
    void calculatesMeanWithNegativeFeatures() {
        DataSample sample = sampleWith(new double[]{-5, -1, 3});
        assertEquals(-1.0, sample.averageFeatures(), EPS);
    }

    @Test
    void singleFeatureIsItsOwnMean() {
        DataSample sample = sampleWith(new double[]{7.5});
        assertEquals(7.5, sample.averageFeatures(), EPS);
    }

    @Test
    void handlesAnOverflowingSum() {
        DataSample sample = sampleWith(new double[]{Double.MAX_VALUE, Double.MAX_VALUE});
        assertEquals(Double.MAX_VALUE, sample.averageFeatures(), EPS);
    }

    @Test
    void normalizesWithoutChangingOriginal() {
        DataSample original = sampleWith(new double[]{2, 4, 6});

        DataSample result = original.normalized();

        assertNotSame(original, result);
        assertArrayEquals(new double[]{0, 0.5, 1}, result.getFeatures(), EPS);
        assertArrayEquals(new double[]{2, 4, 6}, original.getFeatures(), EPS);
        assertEquals(original.getId(), result.getId());
        assertEquals(original.getLabel(), result.getLabel());
        assertEquals(original.getStatus(), result.getStatus());
    }

    @Test
    void normalizesUnsortedValuesAndKeepsTheirOrder() {
        DataSample sample = sampleWith(new double[]{2, -2, -1});
        assertArrayEquals(new double[]{1, 0, 0.25}, sample.normalized().getFeatures(), EPS);
    }

    @Test
    void normalizesConstantFeaturesToZeros() {
        DataSample sample = sampleWith(new double[]{3, 3, 3});
        assertArrayEquals(new double[]{0, 0, 0}, sample.normalized().getFeatures(), EPS);
    }

    @Test
    void normalizesSingleFeatureToZero() {
        DataSample sample = sampleWith(new double[]{-9});
        assertArrayEquals(new double[]{0}, sample.normalized().getFeatures(), EPS);
    }

    @Test
    void handlesAnOverflowingRange() {
        DataSample sample = sampleWith(new double[]{-Double.MAX_VALUE, 0, Double.MAX_VALUE});
        assertArrayEquals(new double[]{0, 0.5, 1}, sample.normalized().getFeatures(), EPS);
    }
}
