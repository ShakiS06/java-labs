package edu.course.lab03;

public final class FeatureProcessor {
    private final NormalizationStrategy strategy;

    public FeatureProcessor(NormalizationStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Укажите способ нормализации");
        }
        this.strategy = strategy;
    }

    public double[] process(double[] values) {
        FeatureMath.check(values);
        // Копия защищает входной вектор и при подключении новой стратегии.
        return strategy.normalize(values.clone());
    }
}
