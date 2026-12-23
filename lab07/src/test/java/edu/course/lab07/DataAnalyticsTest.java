package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static edu.course.lab07.SampleStatus.*;
import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {
    private final DataSample fox = new DataSample("S-106", " Fox ", "camera-1", 64, READY);
    private final DataSample cat = new DataSample("S-101", "CAT", "camera-1", 128, READY);
    private final DataSample dog = new DataSample("S-102", " dog", "camera-2", 64, RAW);
    private final DataSample kitten = new DataSample("S-105", "cat", "archive", 16, REJECTED);
    private final List<DataSample> samples = List.of(fox, cat, dog, kitten);

    @Test
    void emptyInputGivesEmptyCollections() {
        assertTrue(DataAnalytics.filterByStatus(List.of(), READY).isEmpty());
        assertTrue(DataAnalytics.sortedLabels(List.of()).isEmpty());
        assertTrue(DataAnalytics.countBySource(List.of()).isEmpty());
        assertTrue(DataAnalytics.sortedByFeatureCountAndId(List.of()).isEmpty());
        assertTrue(DataAnalytics.averageFeaturesBySource(List.of()).isEmpty());
    }

    @Test
    void emptyInputHasNoMaximum() {
        assertTrue(DataAnalytics.maxByFeatureCount(List.of()).isEmpty());
    }

    @Test
    void handlesSingleSample() {
        List<DataSample> one = List.of(fox);
        assertEquals(one, DataAnalytics.filterByStatus(one, READY));
        assertEquals(List.of("fox"), DataAnalytics.sortedLabels(one));
        assertEquals(Map.of("camera-1", 1L), DataAnalytics.countBySource(one));
        assertEquals(Optional.of(fox), DataAnalytics.maxByFeatureCount(one));
        assertEquals(one, DataAnalytics.sortedByFeatureCountAndId(one));
        assertEquals(Map.of("camera-1", 64.0), DataAnalytics.averageFeaturesBySource(one));
    }

    @Test
    void filterKeepsInputOrder() {
        assertEquals(List.of(fox, cat), DataAnalytics.filterByStatus(samples, READY));
        assertEquals(List.of(dog), DataAnalytics.filterByStatus(samples, RAW));
        assertEquals(List.of(kitten), DataAnalytics.filterByStatus(samples, REJECTED));
    }

    @Test
    void noMatchingStatusGivesEmptyList() {
        assertTrue(DataAnalytics.filterByStatus(List.of(fox, cat), RAW).isEmpty());
    }

    @Test
    void normalizesBeforeSortingAndKeepsDuplicateLabels() {
        assertEquals(List.of("cat", "cat", "dog", "fox"), DataAnalytics.sortedLabels(samples));
        assertEquals(" Fox ", fox.getLabel());
    }

    @Test
    void normalizesCyrillicLabels() {
        DataSample owl = new DataSample("S-1", " СОВА ", "camera-1", 1, RAW);
        assertEquals(List.of("сова"), DataAnalytics.sortedLabels(List.of(owl)));
    }

    @Test
    void countsSamplesInEachSourceInKeyOrder() {
        Map<String, Long> counts = DataAnalytics.countBySource(samples);
        assertEquals(Map.of("archive", 1L, "camera-1", 2L, "camera-2", 1L), counts);
        assertEquals(List.of("archive", "camera-1", "camera-2"), List.copyOf(counts.keySet()));
    }

    @Test
    void findsSampleWithMostFeatures() {
        assertEquals(Optional.of(cat), DataAnalytics.maxByFeatureCount(samples));
    }

    @Test
    void maximumUsesLargerIdWhenCountsAreEqual() {
        assertEquals(Optional.of(fox), DataAnalytics.maxByFeatureCount(List.of(dog, fox)));
        assertEquals(Optional.of(fox), DataAnalytics.maxByFeatureCount(List.of(fox, dog)));
    }

    @Test
    void sortsByCountThenById() {
        assertEquals(List.of(kitten, dog, fox, cat),
                DataAnalytics.sortedByFeatureCountAndId(samples));
    }

    @Test
    void keepsEncounterOrderWhenBothKeysAreEqual() {
        DataSample other = new DataSample("S-106", "cat", "archive", 64, REJECTED);
        assertEquals(List.of(kitten, fox, other),
                DataAnalytics.sortedByFeatureCountAndId(List.of(fox, other, kitten)));
    }

    @Test
    void averagesFeatureCountsSeparatelyForEachSource() {
        Map<String, Double> averages = DataAnalytics.averageFeaturesBySource(samples);
        assertEquals(Map.of("archive", 16.0, "camera-1", 96.0, "camera-2", 64.0), averages);
        assertEquals(List.of("archive", "camera-1", "camera-2"), List.copyOf(averages.keySet()));
    }

    @Test
    void averageKeepsFractionalPart() {
        DataSample extra = new DataSample("S-107", "dog", "camera-1", 65, RAW);
        assertEquals(Map.of("camera-1", 64.5),
                DataAnalytics.averageFeaturesBySource(List.of(fox, extra)));
    }

    @Test
    void allOperationsPreserveMutableInput() {
        List<DataSample> input = new ArrayList<>(samples);
        List<DataSample> before = new ArrayList<>(input);

        DataAnalytics.filterByStatus(input, READY);
        assertEquals(before, input);
        DataAnalytics.sortedLabels(input);
        assertEquals(before, input);
        DataAnalytics.countBySource(input);
        assertEquals(before, input);
        DataAnalytics.maxByFeatureCount(input);
        assertEquals(before, input);
        List<DataSample> sorted = DataAnalytics.sortedByFeatureCountAndId(input);
        assertNotSame(input, sorted);
        assertEquals(before, input);
        DataAnalytics.averageFeaturesBySource(input);
        assertEquals(before, input);
    }
}
