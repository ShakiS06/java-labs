package edu.course.lab06;

import java.util.List;

public final class AnalyticsDemo {
    private AnalyticsDemo() {
    }

    // Три корректных наблюдения из примера ЛР 5 и одно новое с 64 признаками.
    public static List<DataSample> exampleSamples() {
        return List.of(
                new DataSample("S-106", "лиса", "camera-1", 64, SampleStatus.READY),
                new DataSample("S-101", "cat", "camera-1", 128, SampleStatus.READY),
                new DataSample("S-102", "собака", "камера; 2", 64, SampleStatus.RAW),
                new DataSample("S-105", "кот \"Барсик\"", "архив", 16, SampleStatus.REJECTED)
        );
    }

    public static void main(String[] args) {
        List<DataSample> samples = exampleSamples();
        System.out.println("Количество по статусам — " + SampleAnalytics.countByStatus(samples));
        System.out.println("Источники — " + SampleAnalytics.uniqueSources(samples));

        System.out.println("Сортировка по числу признаков и идентификатору");
        List<DataSample> sorted = SampleAnalytics.sortedByFeatureCountAndId(samples);
        for (DataSample sample : sorted) {
            System.out.println(sample.getId() + " | " + sample.getFeatureCount()
                    + " | " + sample.getLabel());
        }

        Stack<DataSample> stack = new Stack<>();
        for (DataSample sample : samples) {
            stack.push(sample);
        }
        System.out.println("Извлечение из стека в обратном порядке");
        while (!stack.isEmpty()) {
            System.out.println(stack.pop().getId());
        }
    }
}
