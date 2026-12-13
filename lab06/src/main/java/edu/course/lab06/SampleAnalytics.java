package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SampleAnalytics {
    private SampleAnalytics() {
    }

    /** В результат входят только встретившиеся статусы. */
    public static Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (DataSample sample : samples) {
            SampleStatus status = sample.getStatus();
            int previous = counts.getOrDefault(status, 0);
            counts.put(status, previous + 1);
        }
        return counts;
    }

    /** Источники идут в порядке первого появления. */
    public static Set<String> uniqueSources(List<DataSample> samples) {
        Set<String> sources = new LinkedHashSet<>();
        for (DataSample sample : samples) {
            sources.add(sample.getSource());
        }
        return sources;
    }

    /** Сначала сравниваем количество признаков, при совпадении — идентификатор. */
    public static List<DataSample> sortedByFeatureCountAndId(List<DataSample> samples) {
        List<DataSample> sorted = new ArrayList<>(samples);
        Comparator<DataSample> order = Comparator.comparingInt(DataSample::getFeatureCount)
                .thenComparing(DataSample::getId);
        sorted.sort(order);
        return sorted;
    }
}
