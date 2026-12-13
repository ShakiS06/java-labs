package edu.course.lab03;

public final class MeanCenteringNormalization implements NormalizationStrategy {
    @Override
    public double[] normalize(double[] values) {
        FeatureMath.check(values);
        double[] result = FeatureMath.shiftedCopy(values);
        double mean = FeatureMath.mean(result);

        for (int i = 0; i < values.length; i++) {
            result[i] -= mean;
            if (!Double.isFinite(result[i])) {
                throw new ArithmeticException("Отклонение выходит за пределы double");
            }
        }
        return result;
    }
}
