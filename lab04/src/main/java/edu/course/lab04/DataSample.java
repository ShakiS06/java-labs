package edu.course.lab04;

/** Значение в реестре. Идентификатор хранится отдельно, в ключе SampleId. */
public final class DataSample {
    private final String label;
    private final double[] features;

    public DataSample(String label, double[] features) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Метка не должна быть пустой");
        }
        if (features == null || features.length == 0) {
            throw new IllegalArgumentException("Нужен хотя бы один признак");
        }
        this.label = label;
        this.features = features.clone();
        for (double feature : this.features) {
            if (!Double.isFinite(feature)) {
                throw new IllegalArgumentException("Признаки должны быть конечными числами");
            }
        }
    }

    public String getLabel() {
        return label;
    }

    public double[] getFeatures() {
        return features.clone();
    }
}
