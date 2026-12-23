package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordProcessorTest {
    @Test
    void preparesWordsWithoutChangingInput() {
        List<String> words = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> before = new ArrayList<>(words);

        List<String> result = WordProcessor.prepareWords(words);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(before, words);
        assertNotSame(words, result);
    }

    @Test
    void skipsEmptyStrings() {
        assertTrue(WordProcessor.prepareWords(List.of("", "")).isEmpty());
    }

    @Test
    void sortsAfterChangingCaseAndKeepsDuplicates() {
        assertEquals(List.of("A", "A", "Z", "AB"),
                WordProcessor.prepareWords(List.of("ab", "Z", "a", "A")));
    }
}
