package edu.course.lab01;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseToolkitTest {

    // Подготовительная часть
    @Test
    void returnsTrueForNegativeEvenNumber() {
        int number = -8;

        boolean result = CourseToolkit.isEven(number);

        assertTrue(result);
    }

    // Простые числа
    @Test
    void rejectsNegativeNumberAsPrime() {
        assertFalse(CourseToolkit.isPrime(-5));
    }

    @Test
    void rejectsZeroAsPrime() {
        assertFalse(CourseToolkit.isPrime(0));
    }

    @Test
    void rejectsOneAsPrime() {
        assertFalse(CourseToolkit.isPrime(1));
    }

    @Test
    void recognizesTwoAsPrime() {
        assertTrue(CourseToolkit.isPrime(2));
    }

    @Test
    void recognizesOddPrime() {
        assertTrue(CourseToolkit.isPrime(17));
    }

    @Test
    void rejectsCompositeNumber() {
        assertFalse(CourseToolkit.isPrime(15));
    }

    @Test
    void rejectsSquareOfPrime() {
        int number = 49;

        boolean result = CourseToolkit.isPrime(number);

        assertFalse(result);
    }

    // Палиндромы
    @Test
    void recognizesOddLengthPalindrome() {
        String text = "казак";

        boolean result = CourseToolkit.isPalindrome(text);

        assertTrue(result);
    }

    @Test
    void recognizesEvenLengthPalindrome() {
        assertTrue(CourseToolkit.isPalindrome("abba"));
    }

    @Test
    void rejectsMismatchInsideString() {
        assertFalse(CourseToolkit.isPalindrome("abca"));
    }

    @Test
    void respectsLetterCase() {
        assertFalse(CourseToolkit.isPalindrome("Казак"));
    }

    @Test
    void respectsSpaces() {
        // Без пробела получилось бы "казак".
        assertFalse(CourseToolkit.isPalindrome("ка зак"));
    }

    @Test
    void rejectsNullText() {
        assertThrows(IllegalArgumentException.class,
                () -> CourseToolkit.isPalindrome(null));
    }

    // Среднее арифметическое
    @Test
    void returnsFractionalAverage() {
        int[] values = {1, 2, 3, 4};

        double result = CourseToolkit.average(values);

        assertEquals(2.5, result, 1e-9);
    }

    @Test
    void averagesNegativeNumbers() {
        int[] values = {-2, -3, -4, -5};
        assertEquals(-3.5, CourseToolkit.average(values), 1e-9);
    }

    @Test
    void averagesOneElement() {
        int[] values = {7};
        assertEquals(7.0, CourseToolkit.average(values), 1e-9);
    }

    @Test
    void averagePreservesArray() {
        int[] values = {4, 1, 3, 2};
        int[] original = values.clone();

        CourseToolkit.average(values);

        assertArrayEquals(original, values);
    }

    @Test
    void averageRejectsEmptyArray() {
        int[] values = {};
        assertThrows(IllegalArgumentException.class,
                () -> CourseToolkit.average(values));
    }

    @Test
    void averageRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> CourseToolkit.average(null));
    }

    // Дополнительное задание. Минимум и максимум
    @Test
    void findsMinimumAmongPositiveNumbers() {
        int[] values = {5, 2, 8, 1};
        int[] original = values.clone();

        int result = CourseToolkit.min(values);

        assertEquals(1, result);
        assertArrayEquals(original, values);
    }

    @Test
    void findsMaximumAmongNegativeNumbers() {
        int[] values = {-5, -2, -8, -4};
        int[] original = values.clone();

        int result = CourseToolkit.max(values);

        assertEquals(-2, result);
        assertArrayEquals(original, values);
    }

    @Test
    void findsMinimumOfOneElement() {
        assertEquals(-7, CourseToolkit.min(new int[]{-7}));
    }

    @Test
    void findsMaximumOfOneElement() {
        assertEquals(6, CourseToolkit.max(new int[]{6}));
    }

    @Test
    void minRejectsEmptyArray() {
        assertThrows(IllegalArgumentException.class,
                () -> CourseToolkit.min(new int[0]));
    }

    @Test
    void minRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> CourseToolkit.min(null));
    }

    @Test
    void maxRejectsEmptyArray() {
        assertThrows(IllegalArgumentException.class,
                () -> CourseToolkit.max(new int[0]));
    }

    @Test
    void maxRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> CourseToolkit.max(null));
    }

    // Исходные тесты из шаблона
    @Test
    void returnsTrueForEvenNumber() {
        boolean result = CourseToolkit.isEven(8);

        assertTrue(result);
    }

    @Test
    void returnsFalseForOddNumber() {
        boolean result = CourseToolkit.isEven(7);

        assertFalse(result);
    }
}