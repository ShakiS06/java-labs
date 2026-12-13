package edu.course.lab05;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleRowParserTest {
    @Test
    void preservesSemicolonInsideQuotes() {
        assertEquals(List.of("a", "камера; 2", "b"),
                SampleRowParser.split("a;\"камера; 2\";b"));
    }

    @Test
    void decodesEscapedQuotes() {
        assertEquals(List.of("кот \"Барсик\""),
                SampleRowParser.split("\"кот \"\"Барсик\"\"\""));
    }

    @Test
    void preservesLeadingMiddleAndTrailingEmptyFields() {
        assertEquals(List.of("", "x", "", ""), SampleRowParser.split(";x;;"));
    }

    @Test
    void trimsOnlyOutsideQuotedText() {
        assertEquals(List.of("cat", " dog ", "fox"),
                SampleRowParser.split(" cat ;  \" dog \" ; fox "));
    }

    @Test
    void handlesQuotedEmptyField() {
        assertEquals(List.of("a", "", "b"), SampleRowParser.split("a;\"\";b"));
    }

    @Test
    void handlesQuotedFirstAndLastField() {
        assertEquals(List.of("a;b", "c;d"), SampleRowParser.split("\"a;b\";\"c;d\""));
    }

    @Test
    void rejectsUnclosedField() {
        assertThrows(IllegalArgumentException.class, () -> SampleRowParser.split("a;\"b;c"));
    }

    @Test
    void rejectsQuoteInBareText() {
        assertThrows(IllegalArgumentException.class, () -> SampleRowParser.split("ab\"c"));
    }

    @Test
    void rejectsUnexpectedCharacterAfterClosingQuote() {
        assertThrows(IllegalArgumentException.class, () -> SampleRowParser.split("\"a\"x;b"));
    }
}
