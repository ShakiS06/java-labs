package edu.course.lab05;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class ExampleFileTest {
    @TempDir
    Path tempDir;

    @Test
    void loadsExampleWithTwoInvalidRows() throws IOException {
        // Файл доступен и в IntelliJ IDEA, и при запуске из корня проекта.
        Path file = tempDir.resolve("samples.csv");
        try (InputStream input = getClass().getResourceAsStream("/samples.csv")) {
            assertNotNull(input);
            Files.copy(input, file);
        }

        LoadResult result = new SampleFileLoader().load(file);

        assertEquals(3, result.getSamples().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
        assertEquals("камера; 2", result.getSamples().get(1).getSource());
        assertEquals("кот \"Барсик\"", result.getSamples().get(2).getLabel());

        assertEquals(2, result.getErrors().size());
        assertEquals(4, result.getErrors().get(0).getLineNumber());
        assertEquals("featureCount", result.getErrors().get(0).getField());
        assertEquals(5, result.getErrors().get(1).getLineNumber());
        assertEquals("status", result.getErrors().get(1).getField());
    }
}
