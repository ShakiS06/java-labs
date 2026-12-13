package edu.course.lab05;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {
    @Test
    void rejectsBlankId() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(" ", "cat", "cam", 2, SampleStatus.READY));
    }

    @Test
    void rejectsNullLabel() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", null, "cam", 2, SampleStatus.READY));
    }

    @Test
    void rejectsBlankSource() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "", 2, SampleStatus.READY));
    }

    @Test
    void rejectsNonPositiveCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "cam", 0, SampleStatus.RAW));
    }

    @Test
    void rejectsNullStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "cam", 2, null));
    }

    @Test
    void resultKeepsSnapshotOfInputLists() {
        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();
        samples.add(new DataSample("S-1", "cat", "cam", 2, SampleStatus.RAW));
        errors.add(new ValidationError(3, "id", "Пустое поле"));

        LoadResult result = new LoadResult(samples, errors);
        samples.clear();
        errors.clear();

        assertEquals(1, result.getSamples().size());
        assertEquals(1, result.getErrors().size());
    }

    @Test
    void resultDoesNotAllowChangesThroughGetters() {
        LoadResult result = new LoadResult(List.of(), List.of());
        DataSample sample = new DataSample("S-1", "cat", "cam", 2, SampleStatus.READY);
        ValidationError error = new ValidationError(3, "id", "Пустое поле");

        assertThrows(UnsupportedOperationException.class, () -> result.getSamples().add(sample));
        assertThrows(UnsupportedOperationException.class, () -> result.getErrors().add(error));
    }
}
