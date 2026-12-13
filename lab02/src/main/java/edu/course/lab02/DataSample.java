package edu.course.lab02;

public final class DataSample {
    private final String id;
    private final String label;
    private SampleStatus status;
    private final double[] features;

    public DataSample(String id, String label, SampleStatus status, double[] features) {
        this.id = new SampleId(id).value();
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Метка не может быть пустой");
        }
        if (status == null) {
            throw new IllegalArgumentException("Укажите статус наблюдения");
        }
        if (features == null || features.length == 0) {
            throw new IllegalArgumentException("Нужен хотя бы один признак");
        }

        this.label = label;
        this.status = status;
        this.features = features.clone();
        for (double feature : this.features) {
            if (!Double.isFinite(feature)) {
                throw new IllegalArgumentException("Признаки должны быть конечными числами");
            }
        }
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public SampleStatus getStatus() {
        return status;
    }

    public double[] getFeatures() {
        return features.clone();
    }

    public void changeStatus(SampleStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Статус не может быть null");
        }
        status = newStatus;
    }

    public boolean isReady() {
        return status == SampleStatus.READY;
    }

    public double averageFeatures() {
        double sum = 0;
        for (double feature : features) {
            sum += feature;
        }
        if (Double.isFinite(sum)) {
            return sum / features.length;
        }

        // Если сумма переполнилась, сначала уменьшаем все значения.
        double scaledSum = 0;
        for (double feature : features) {
            scaledSum += feature / Double.MAX_VALUE;
        }
        return (scaledSum / features.length) * Double.MAX_VALUE;
    }

    /** Возвращает новое наблюдение с признаками в диапазоне от 0 до 1. */
    public DataSample normalized() {
        double min = features[0];
        double max = features[0];
        for (double feature : features) {
            if (feature < min) {
                min = feature;
            }
            if (feature > max) {
                max = feature;
            }
        }

        double[] result = new double[features.length];
        // При одинаковых признаках оставляем нули, чтобы не делить на ноль.
        if (max != min) {
            double range = max - min;
            for (int i = 0; i < features.length; i++) {
                if (Double.isFinite(range)) {
                    result[i] = (features[i] - min) / range;
                } else {
                    // Половины сохраняют пропорции при переполнении разности.
                    result[i] = (features[i] / 2 - min / 2) / (max / 2 - min / 2);
                }
            }
        }
        return new DataSample(id, label, status, result);
    }
}
