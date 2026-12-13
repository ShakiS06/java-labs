package edu.course.lab03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MinMaxNormalizationTest {
    private final NormalizationStrategy strategy = new MinMaxNormalization();
    private static final double EPS = 1e-9;

    @Test
    void mapsMinimumToZeroAndMaximumToOne() {
        double[] input = {2, 4, 6};
        double[] result = strategy.normalize(input);

        assertArrayEquals(new double[]{0, 0.5, 1}, result, EPS);
        assertArrayEquals(new double[]{2, 4, 6}, input);
        assertNotSame(input, result);
    }

    @Test
    void preservesOrderWithMixedSigns() {
        double[] result = strategy.normalize(new double[]{2, -2, -1});
        assertArrayEquals(new double[]{1, 0, 0.25}, result, EPS);
    }

    @Test
    void constantVectorGivesZeros() {
        assertArrayEquals(new double[]{0, 0}, strategy.normalize(new double[]{-5, -5}), EPS);
    }

    @Test
    void singleValueGivesZero() {
        assertArrayEquals(new double[]{0}, strategy.normalize(new double[]{7}), EPS);
    }

    @Test
    void handlesVeryLargeRange() {
        double[] input = {-Double.MAX_VALUE, 0, Double.MAX_VALUE};
        assertArrayEquals(new double[]{0, 0.5, 1}, strategy.normalize(input), EPS);
    }

    @Test
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> strategy.normalize(null));
    }

    @Test
    void rejectsEmptyVector() {
        assertThrows(IllegalArgumentException.class, () -> strategy.normalize(new double[0]));
    }

    @Test
    void rejectsNaN() {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.normalize(new double[]{1, Double.NaN}));
    }
}
