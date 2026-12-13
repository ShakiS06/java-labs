package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SampleFileLoaderTest {
    private static final String HEADER = "id;label;source;featureCount;status";
    private static final String VALID = "S-101;cat;camera-1;128;READY";

    @TempDir
    Path tempDir;

    private final SampleFileLoader loader = new SampleFileLoader();

    private LoadResult read(String... lines) throws IOException {
        Path file = tempDir.resolve("observations.csv");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return loader.load(file);
    }

    private void checkOneError(LoadResult result, int line, String field) {
        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        ValidationError error = result.getErrors().get(0);
        assertEquals(line, error.getLineNumber());
        assertEquals(field, error.getField());
        assertFalse(error.getMessage().isBlank());
    }

    @Test
    void readsValidSample() throws IOException {
        LoadResult result = read(HEADER, VALID);
        assertTrue(result.getErrors().isEmpty());
        assertEquals(1, result.getSamples().size());

        DataSample sample = result.getSamples().get(0);
        assertEquals("S-101", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals("camera-1", sample.getSource());
        assertEquals(128, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
    }

    @Test
    void readsUnicode() throws IOException {
        LoadResult result = read(HEADER, "Н-1;кошка;камера № 2;1;RAW");
        assertTrue(result.getErrors().isEmpty());
        DataSample sample = result.getSamples().get(0);
        assertEquals("Н-1", sample.getId());
        assertEquals("кошка", sample.getLabel());
        assertEquals("камера № 2", sample.getSource());
    }

    @Test
    void readsUtf8BomAndWindowsLineEndings() throws IOException {
        Path file = tempDir.resolve("windows.csv");
        Files.writeString(file, "\uFEFF" + HEADER + "\r\n" + VALID + "\r\n",
                StandardCharsets.UTF_8);
        LoadResult result = loader.load(file);
        assertTrue(result.getErrors().isEmpty());
        assertEquals(1, result.getSamples().size());
    }

    @Test
    void acceptsHeaderOnly() throws IOException {
        LoadResult result = read(HEADER);
        assertTrue(result.getSamples().isEmpty());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void reportsMissingHeaderInEmptyFile() throws IOException {
        checkOneError(read(), 1, "header");
    }

    @Test
    void rejectsWrongColumnOrderBeforeReadingData() throws IOException {
        checkOneError(read("label;id;source;featureCount;status", VALID), 1, "header");
    }

    @Test
    void reportsEmptyId() throws IOException {
        checkOneError(read(HEADER, ";cat;camera;2;READY"), 2, "id");
    }

    @Test
    void reportsBlankLabel() throws IOException {
        checkOneError(read(HEADER, "S-1;   ;camera;2;READY"), 2, "label");
    }

    @Test
    void reportsEmptySource() throws IOException {
        checkOneError(read(HEADER, "S-1;cat;;2;READY"), 2, "source");
    }

    @Test
    void reportsEmptyCountJustOnce() throws IOException {
        checkOneError(read(HEADER, "S-1;cat;camera;;READY"), 2, "featureCount");
    }

    @Test
    void recognisesEmptyLastField() throws IOException {
        checkOneError(read(HEADER, "S-1;cat;camera;2;"), 2, "status");
    }

    @Test
    void reportsBadInteger() throws IOException {
        checkOneError(read(HEADER, "S-1;cat;camera;bad;READY"), 2, "featureCount");
    }

    @Test
    void rejectsOutOfRangeInteger() throws IOException {
        checkOneError(read(HEADER, "S-1;cat;camera;2147483648;READY"), 2, "featureCount");
    }

    @Test
    void rejectsZeroFeatures() throws IOException {
        checkOneError(read(HEADER, "S-1;cat;camera;0;READY"), 2, "featureCount");
    }

    @Test
    void rejectsNegativeCount() throws IOException {
        checkOneError(read(HEADER, "S-1;cat;camera;-1;READY"), 2, "featureCount");
    }

    @Test
    void reportsUnknownStatus() throws IOException {
        LoadResult result = read(HEADER, "S-1;cat;camera;2;UNKNOWN");
        checkOneError(result, 2, "status");
        assertTrue(result.getErrors().get(0).getMessage().contains("UNKNOWN"));
    }

    @Test
    void reportsTooFewColumns() throws IOException {
        checkOneError(read(HEADER, "S-1;cat;2;READY"), 2, "row");
    }

    @Test
    void reportsTooManyColumns() throws IOException {
        checkOneError(read(HEADER, "S-1;cat;camera;2;READY;extra"), 2, "row");
    }

    @Test
    void collectsIndependentErrorsInSameRow() throws IOException {
        LoadResult result = read(HEADER, "S-2;;camera;bad;UNKNOWN");
        assertTrue(result.getSamples().isEmpty());
        List<ValidationError> errors = result.getErrors();
        assertEquals(3, errors.size());
        assertEquals("label", errors.get(0).getField());
        assertEquals("featureCount", errors.get(1).getField());
        assertEquals("status", errors.get(2).getField());
        for (ValidationError error : errors) {
            assertEquals(2, error.getLineNumber());
        }
    }

    @Test
    void keepsOrderAndPhysicalLineNumbersWithBlankLines() throws IOException {
        LoadResult result = read(HEADER, VALID, "", "   ", "S-2;dog;web;bad;RAW",
                "S-3;fox;archive;12;REJECTED", "S-4;cat;web;2;INVALID");

        assertEquals(2, result.getSamples().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
        assertEquals("S-3", result.getSamples().get(1).getId());
        assertEquals(2, result.getErrors().size());
        assertEquals(5, result.getErrors().get(0).getLineNumber());
        assertEquals(7, result.getErrors().get(1).getLineNumber());
    }

    @Test
    void continuesAfterBrokenQuotes() throws IOException {
        LoadResult result = read(HEADER, "S-1;\"cat;cam;1;READY", VALID);
        assertEquals(1, result.getErrors().size());
        assertEquals("row", result.getErrors().get(0).getField());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals(1, result.getSamples().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
    }

    @Test
    void reusingLoaderDoesNotKeepPreviousErrors() throws IOException {
        LoadResult first = read(HEADER, "bad");
        LoadResult second = read(HEADER, VALID);
        assertEquals(1, first.getErrors().size());
        assertTrue(second.getErrors().isEmpty());
        assertEquals(1, second.getSamples().size());
    }

    @Test
    void missingFilePreservesOriginalCause() {
        Path missing = tempDir.resolve("missing.csv");
        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> loader.load(missing));

        assertInstanceOf(NoSuchFileException.class, error.getCause());
        assertTrue(error.getMessage().contains("missing.csv"));
    }

    @Test
    void directoryIsNotAReadableDataFile() {
        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> loader.load(tempDir));
        assertInstanceOf(IOException.class, error.getCause());
    }

    @Test
    void invalidUtf8PreservesIoException() throws IOException {
        Path path = tempDir.resolve("invalid.csv");
        Files.write(path, new byte[]{(byte) 0xC3, 0x28});
        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> loader.load(path));
        assertInstanceOf(IOException.class, error.getCause());
    }
}
