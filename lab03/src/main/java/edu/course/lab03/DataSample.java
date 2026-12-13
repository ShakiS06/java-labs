package edu.course.lab03;

// Для этой работы наблюдению достаточно одного вектора признаков.
public final class DataSample {
    private final double[] features;

    public DataSample(double[] features) {
        FeatureMath.check(features);
        this.features = features.clone();
    }

    public double[] getFeatures() {
        return features.clone();
    }
}
