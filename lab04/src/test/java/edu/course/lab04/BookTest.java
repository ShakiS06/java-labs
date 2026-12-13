package edu.course.lab04;

import java.util.HashMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {
    @Test
    void findsBookByAnotherInstanceWithSameIsbn() {
        Book first = new Book("9780134685991", "Effective Java");
        Book second = new Book("9780134685991", "Effective Java, 3rd Edition");
        HashMap<Book, String> shelves = new HashMap<>();

        shelves.put(first, "A-12");

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals("A-12", shelves.get(second));
    }

    @Test
    void identicalTitlesDoNotMakeDifferentIsbnsEqual() {
        Book first = new Book("9780134685991", "Effective Java");
        Book second = new Book("9780321356680", "Effective Java");
        assertNotEquals(first, second);
    }

    @Test
    void doesNotEqualNullOrOtherType() {
        Book book = new Book("9780134685991", "Effective Java");
        assertFalse(book.equals(null));
        assertFalse(book.equals("9780134685991"));
    }

    @Test
    void retainsIsbnAndTitle() {
        Book book = new Book("9780134685991", "Effective Java");
        assertEquals("9780134685991", book.getIsbn());
        assertEquals("Effective Java", book.getTitle());
    }

    @Test
    void rejectsMissingIsbn() {
        assertThrows(IllegalArgumentException.class, () -> new Book(null, "Книга"));
        assertThrows(IllegalArgumentException.class, () -> new Book(" ", "Книга"));
    }

    @Test
    void rejectsMissingTitle() {
        assertThrows(IllegalArgumentException.class, () -> new Book("9780134685991", null));
        assertThrows(IllegalArgumentException.class, () -> new Book("9780134685991", ""));
    }
}
