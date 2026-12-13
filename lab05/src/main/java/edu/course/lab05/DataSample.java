package edu.course.lab05;

/** Одна корректная запись. Файл содержит количество признаков, а не их значения. */
public final class DataSample {
    private final String id;
    private final String label;
    private final String source;
    private final int featureCount;
    private final SampleStatus status;

    public DataSample(String id, String label, String source, int featureCount, SampleStatus status) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Укажите идентификатор");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Укажите метку");
        }
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("Укажите источник");
        }
        if (featureCount <= 0) {
            throw new IllegalArgumentException("Количество признаков должно быть положительным");
        }
        if (status == null) {
            throw new IllegalArgumentException("Укажите статус");
        }
        this.id = id;
        this.label = label;
        this.source = source;
        this.featureCount = featureCount;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getSource() {
        return source;
    }

    public int getFeatureCount() {
        return featureCount;
    }

    public SampleStatus getStatus() {
        return status;
    }
}
