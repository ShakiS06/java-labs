package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {
    private final DataSample cat =
            new DataSample("S-101", "cat", "camera-1", 128, SampleStatus.READY);
    private final DataSample dog =
            new DataSample("S-102", "собака", "камера; 2", 64, SampleStatus.RAW);
    private final DataSample fox =
            new DataSample("S-106", "лиса", "camera-1", 64, SampleStatus.READY);
    private final DataSample rejected =
            new DataSample("S-105", "кот", "архив", 16, SampleStatus.REJECTED);

    @Test
    void countsSamplesInEachStatus() {
        List<DataSample> samples = List.of(cat, fox, dog, rejected);
        Map<SampleStatus, Integer> counts = SampleAnalytics.countByStatus(samples);

        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(1, counts.get(SampleStatus.RAW));
        assertEquals(1, counts.get(SampleStatus.REJECTED));
    }

    @Test
    void countsEveryOccurrenceAndOmitsAbsentStatuses() {
        Map<SampleStatus, Integer> counts = SampleAnalytics.countByStatus(List.of(cat, cat, cat));
        assertEquals(Map.of(SampleStatus.READY, 3), counts);
    }

    @Test
    void emptyInputProducesEmptyCollections() {
        List<DataSample> samples = List.of();
        assertTrue(SampleAnalytics.countByStatus(samples).isEmpty());
        assertTrue(SampleAnalytics.uniqueSources(samples).isEmpty());
        assertTrue(SampleAnalytics.sortedByFeatureCountAndId(samples).isEmpty());
    }

    @Test
    void removesRepeatedSourcesInOrderOfFirstAppearance() {
        Set<String> sources = SampleAnalytics.uniqueSources(List.of(cat, dog, fox, rejected));

        assertEquals(List.of("camera-1", "камера; 2", "архив"), new ArrayList<>(sources));
    }

    @Test
    void distinguishesSourcesByCase() {
        DataSample another = new DataSample("S-110", "cat", "Camera-1", 8, SampleStatus.RAW);
        assertEquals(Set.of("camera-1", "Camera-1"),
                SampleAnalytics.uniqueSources(List.of(cat, another)));
    }

    @Test
    void sortsByIncreasingFeatureCount() {
        List<DataSample> result = SampleAnalytics.sortedByFeatureCountAndId(List.of(cat, rejected, dog));
        assertEquals(List.of(rejected, dog, cat), result);
    }

    @Test
    void usesIdToBreakTies() {
        List<DataSample> result = SampleAnalytics.sortedByFeatureCountAndId(List.of(fox, dog));
        assertEquals(List.of(dog, fox), result);
    }

    @Test
    void keepsDuplicateEntries() {
        List<DataSample> result = SampleAnalytics.sortedByFeatureCountAndId(List.of(cat, dog, cat));
        assertEquals(List.of(dog, cat, cat), result);
    }

    @Test
    void keepsOriginalOrderForEqualSortKeys() {
        DataSample another = new DataSample("S-101", "лиса", "архив", 128, SampleStatus.RAW);
        List<DataSample> result = SampleAnalytics.sortedByFeatureCountAndId(List.of(another, dog, cat));
        assertEquals(List.of(dog, another, cat), result);
    }

    @Test
    void handlesLargeFeatureCounts() {
        DataSample large = new DataSample("S-1", "cat", "archive", Integer.MAX_VALUE, SampleStatus.RAW);
        assertEquals(List.of(cat, large), SampleAnalytics.sortedByFeatureCountAndId(List.of(large, cat)));
    }

    @Test
    void analyticsLeaveOriginalListUnchanged() {
        List<DataSample> input = new ArrayList<>(List.of(cat, fox, dog, rejected));
        List<DataSample> before = List.copyOf(input);

        SampleAnalytics.countByStatus(input);
        SampleAnalytics.uniqueSources(input);
        List<DataSample> sorted = SampleAnalytics.sortedByFeatureCountAndId(input);

        assertNotSame(input, sorted);
        assertEquals(before, input);
        assertEquals(List.of(rejected, dog, fox, cat), sorted);
    }

    @Test
    void changesToResultDoNotAffectSingleItemInput() {
        List<DataSample> original = new ArrayList<>(List.of(cat));
        List<DataSample> result = SampleAnalytics.sortedByFeatureCountAndId(original);
        result.clear();
        assertEquals(List.of(cat), original);
    }

    @Test
    void comparesIdsAsTextWhenFeatureCountsAreEqual() {
        DataSample two = new DataSample("S-2", "cat", "a", 16, SampleStatus.READY);
        DataSample ten = new DataSample("S-10", "dog", "b", 16, SampleStatus.READY);
        List<DataSample> sorted = SampleAnalytics.sortedByFeatureCountAndId(List.of(two, ten));
        assertEquals(List.of(ten, two), sorted);
    }
}
