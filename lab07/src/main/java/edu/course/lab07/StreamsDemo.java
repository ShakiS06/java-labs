package edu.course.lab07;

import java.util.List;

public final class StreamsDemo {
    private StreamsDemo() {
    }

    public static List<DataSample> exampleSamples() {
        return List.of(
                new DataSample("S-106", " Fox ", "camera-1", 64, SampleStatus.READY),
                new DataSample("S-101", "CAT", "camera-1", 128, SampleStatus.READY),
                new DataSample("S-102", " dog", "camera-2", 64, SampleStatus.RAW),
                new DataSample("S-105", "cat", "archive", 16, SampleStatus.REJECTED)
        );
    }

    private static List<String> ids(List<DataSample> samples) {
        return samples.stream().map(DataSample::getId).toList();
    }

    public static void main(String[] args) {
        List<DataSample> data = exampleSamples();
        System.out.println("Исходный порядок — " + ids(data));
        System.out.println("Готовые наблюдения — "
                + ids(DataAnalytics.filterByStatus(data, SampleStatus.READY)));
        System.out.println("Метки — " + DataAnalytics.sortedLabels(data));
        System.out.println("Количество по источникам — " + DataAnalytics.countBySource(data));
        String bestId = DataAnalytics.maxByFeatureCount(data)
                .map(DataSample::getId)
                .orElse("нет наблюдений");
        System.out.println("Максимум признаков — " + bestId);
        System.out.println("Сортировка — " + ids(DataAnalytics.sortedByFeatureCountAndId(data)));
        System.out.println("Среднее по источникам — " + DataAnalytics.averageFeaturesBySource(data));
    }
}
