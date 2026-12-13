package edu.course.lab03;

public final class ZScoreNormalization implements NormalizationStrategy {
    @Override
    public double[] normalize(double[] values) {
        FeatureMath.check(values);
        double[] result = FeatureMath.shiftedCopy(values);

        // Общий положительный множитель не меняет z-оценки.
        // Уменьшаем риск переполнения при возведении отклонений в квадрат.
        double scale = 0;
        for (double value : result) {
            scale = Math.max(scale, Math.abs(value));
        }
        if (scale == 0) {
            return result;
        }
        for (int i = 0; i < values.length; i++) {
            result[i] /= scale;
        }

        double mean = FeatureMath.mean(result);
        double sumOfSquares = 0;
        for (int i = 0; i < result.length; i++) {
            result[i] -= mean;
            sumOfSquares += result[i] * result[i];
        }

        // Для всего вектора используем делитель n.
        double standardDeviation = Math.sqrt(sumOfSquares / result.length);
        if (standardDeviation == 0) {
            return new double[values.length];
        }
        for (int i = 0; i < result.length; i++) {
            result[i] /= standardDeviation;
        }
        return result;
    }
}
