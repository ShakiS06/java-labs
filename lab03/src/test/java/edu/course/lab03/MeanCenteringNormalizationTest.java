package edu.course.lab03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MeanCenteringNormalizationTest {
    private final NormalizationStrategy strategy = new MeanCenteringNormalization();
    private static final double EPS = 1e-9;

    @Test
    void subtractsMeanWithoutChangingInput() {
        double[] input = {2, 4, 6};
        double[] result = strategy.normalize(input);

        assertArrayEquals(new double[]{-2, 0, 2}, result, EPS);
        assertArrayEquals(new double[]{2, 4, 6}, input);
        assertNotSame(input, result);
    }

    @Test
    void supportsFractionalMean() {
        double[] result = strategy.normalize(new double[]{-2, 1});
        assertArrayEquals(new double[]{-1.5, 1.5}, result, EPS);
    }

    @Test
    void constantVectorGivesZeros() {
        double[] result = strategy.normalize(new double[]{0.1, 0.1, 0.1});
        assertArrayEquals(new double[]{0, 0, 0}, result, EPS);
    }

    @Test
    void singleValueGivesZero() {
        assertArrayEquals(new double[]{0}, strategy.normalize(new double[]{-3}), EPS);
    }

    @Test
    void handlesAnOverflowingSum() {
        double m = Double.MAX_VALUE;
        double[] result = strategy.normalize(new double[]{m, m, 0, 0});
        assertArrayEquals(new double[]{m / 2, m / 2, -m / 2, -m / 2}, result, EPS);
    }

    @Test
    void signalsUnrepresentableDeviation() {
        double m = Double.MAX_VALUE;
        assertThrows(ArithmeticException.class, () -> strategy.normalize(new double[]{m, m, -m}));
    }

    @Test
    void centersLargeAdjacentValues() {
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
    void rejectsInfinity() {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.normalize(new double[]{Double.POSITIVE_INFINITY}));
    }
}
