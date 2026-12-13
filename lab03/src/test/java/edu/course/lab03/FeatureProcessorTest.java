package edu.course.lab03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FeatureProcessorTest {
    private static final double EPS = 1e-9;

    @Test
    void changesStrategyForTheSameVector() {
        DataSample sample = new DataSample(new double[]{2, 4, 6});
        double[] input = sample.getFeatures();

        FeatureProcessor minMax = new FeatureProcessor(new MinMaxNormalization());
        FeatureProcessor centering = new FeatureProcessor(new MeanCenteringNormalization());
        FeatureProcessor zScore = new FeatureProcessor(new ZScoreNormalization());

        assertArrayEquals(new double[]{0, 0.5, 1}, minMax.process(input), EPS);
        assertArrayEquals(new double[]{-2, 0, 2}, centering.process(input), EPS);
        assertArrayEquals(new double[]{-1.224744871, 0, 1.224744871}, zScore.process(input), EPS);
        assertArrayEquals(new double[]{2, 4, 6}, input);
        assertArrayEquals(input, sample.getFeatures());
    }

    @Test
    void changingResultDoesNotChangeInput() {
        FeatureProcessor processor = new FeatureProcessor(new MinMaxNormalization());
        double[] input = {2, 4, 6};
        double[] result = processor.process(input);
        result[0] = 100;
        assertArrayEquals(new double[]{2, 4, 6}, input);
    }

    @Test
    void rejectsNullStrategy() {
        assertThrows(IllegalArgumentException.class, () -> new FeatureProcessor(null));
    }

    @Test
    void rejectsNullVector() {
        FeatureProcessor processor = new FeatureProcessor(new MinMaxNormalization());
        assertThrows(IllegalArgumentException.class, () -> processor.process(null));
    }

    @Test
    void rejectsEmptyVector() {
        FeatureProcessor processor = new FeatureProcessor(new MeanCenteringNormalization());
        assertThrows(IllegalArgumentException.class, () -> processor.process(new double[0]));
    }

    @Test
    void sampleCopiesInput() {
        double[] values = {1, 2};
        DataSample sample = new DataSample(values);
        values[0] = 100;
        assertArrayEquals(new double[]{1, 2}, sample.getFeatures());
    }

    @Test
    void sampleReturnsCopy() {
        DataSample sample = new DataSample(new double[]{1, 2});
        double[] copy = sample.getFeatures();
        copy[1] = -1;
        assertArrayEquals(new double[]{1, 2}, sample.getFeatures());
    }

    @Test
    void sampleRejectsInvalidFeatures() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(new double[]{1, Double.NEGATIVE_INFINITY}));
    }
}
