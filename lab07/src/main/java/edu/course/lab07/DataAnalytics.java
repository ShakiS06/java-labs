package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class DataAnalytics {
    // При равном числе признаков сравниваем строковые идентификаторы.
    private static final Comparator<DataSample> BY_COUNT_AND_ID =
            Comparator.comparingInt(DataSample::getFeatureCount)
                    .thenComparing(DataSample::getId);

    private DataAnalytics() {
    }

    public static List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        return samples.stream()
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }

    public static List<String> sortedLabels(List<DataSample> samples) {
        return samples.stream()
                .map(DataSample::getLabel)
                .map(label -> label.strip().toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    public static Map<String, Long> countBySource(List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(DataSample::getSource,
                        TreeMap::new, Collectors.counting()));
    }

    public static Optional<DataSample> maxByFeatureCount(List<DataSample> samples) {
        return samples.stream().max(BY_COUNT_AND_ID);
    }

    public static List<DataSample> sortedByFeatureCountAndId(List<DataSample> samples) {
        return samples.stream()
                .sorted(BY_COUNT_AND_ID)
                .toList();
    }

    public static Map<String, Double> averageFeaturesBySource(List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(DataSample::getSource,
                        TreeMap::new, Collectors.averagingInt(DataSample::getFeatureCount)));
    }
}
