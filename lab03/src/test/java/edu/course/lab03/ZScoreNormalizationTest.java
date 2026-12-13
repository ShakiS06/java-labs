package edu.course.lab03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ZScoreNormalizationTest {
    private final NormalizationStrategy strategy = new ZScoreNormalization();
    private static final double EPS = 1e-9;

    @Test
    void usesPopulationStandardDeviation() {
        double[] input = {2, 4, 6};
        double[] result = strategy.normalize(input);

        assertArrayEquals(new double[]{-1.224744871, 0, 1.224744871}, result, EPS);
        assertArrayEquals(new double[]{2, 4, 6}, input);
        assertNotSame(input, result);
    }

    @Test
    void acceptsNegativeValues() {
        double[] result = strategy.normalize(new double[]{-2, -8});
        assertArrayEquals(new double[]{1, -1}, result, EPS);
    }

    @Test
    void allZerosGiveZeros() {
        assertArrayEquals(new double[]{0, 0}, strategy.normalize(new double[]{0, 0}), EPS);
    }

    @Test
    void constantNonzeroVectorGivesZeros() {
        double[] result = strategy.normalize(new double[]{0.1, 0.1, 0.1});
        assertArrayEquals(new double[]{0, 0, 0}, result, EPS);
    }

    @Test
    void singleValueGivesZero() {
        assertArrayEquals(new double[]{0}, strategy.normalize(new double[]{12}), EPS);
    }

    @Test
    void handlesLargeMagnitudes() {
        double[] input = {-Double.MAX_VALUE, Double.MAX_VALUE};
        assertArrayEquals(new double[]{-1, 1}, strategy.normalize(input), EPS);
    }

    @Test
    void preservesSmallDifferencesBetweenLargeValues() {
        double[] input = {1.5e16, 1.5e16 + 2};
        assertArrayEquals(new double[]{-1, 1}, strategy.normalize(input), EPS);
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
                () -> strategy.normalize(new double[]{Double.NaN}));
    }
}
