package edu.course.lab03;

public final class MinMaxNormalization implements NormalizationStrategy {
    @Override
    public double[] normalize(double[] values) {
        FeatureMath.check(values);
        double min = values[0];
        double max = values[0];
        for (double value : values) {
            if (value < min) {
                min = value;
            }
            if (value > max) {
                max = value;
            }
        }

        double[] result = new double[values.length];
        if (min == max) {
            return result;
        }

        double range = max - min;
        for (int i = 0; i < values.length; i++) {
            if (Double.isFinite(range)) {
                result[i] = (values[i] - min) / range;
            } else {
                // У очень больших чисел разность может не поместиться в double.
                result[i] = (values[i] / 2 - min / 2) / (max / 2 - min / 2);
            }
        }
        return result;
    }
}
