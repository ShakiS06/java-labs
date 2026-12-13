package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChainedHashTableTest {
    private final SampleId a = new SampleId("Aa", 7);
    private final SampleId b = new SampleId("BB", 7);
    private final SampleId c = new SampleId("images", 8);
    private final DataSample cat = new DataSample("cat", new double[]{2, 4});
    private final DataSample dog = new DataSample("dog", new double[]{1, 3});
    private final DataSample fox = new DataSample("fox", new double[]{0, 5});

    // Одна ячейка заставляет все три ключа попасть в общую цепочку.
    private ChainedHashTable threeEntries() {
        ChainedHashTable table = new ChainedHashTable(1);
        table.put(a, cat);
        table.put(b, dog);
        table.put(c, fox);
        return table;
    }

    @Test
    void emptyTableContainsNoKeys() {
        ChainedHashTable table = new ChainedHashTable();
        assertNull(table.get(a));
        assertFalse(table.containsKey(a));
        assertEquals(0, table.size());
    }

    @Test
    void equalHashCodesDoNotMixValues() {
        ChainedHashTable table = new ChainedHashTable();
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, b);
        assertNull(table.put(a, cat));
        assertNull(table.put(b, dog));
        assertSame(cat, table.get(new SampleId("Aa", 7)));
        assertSame(dog, table.get(new SampleId("BB", 7)));
        assertEquals(2, table.size());
    }

    @Test
    void replacesValueInsideChain() {
        ChainedHashTable table = threeEntries();
        assertSame(dog, table.put(new SampleId("BB", 7), cat));
        assertSame(cat, table.get(b));
        assertSame(fox, table.get(c));
        assertEquals(3, table.size());
    }

    @Test
    void removesHead() {
        ChainedHashTable table = threeEntries();
        assertSame(fox, table.remove(c));
        assertFalse(table.containsKey(c));
        assertSame(dog, table.get(b));
        assertSame(cat, table.get(a));
        assertEquals(2, table.size());
    }

    @Test
    void removesMiddleNode() {
        ChainedHashTable table = threeEntries();
        assertSame(dog, table.remove(new SampleId("BB", 7)));
        assertNull(table.get(b));
        assertSame(fox, table.get(c));
        assertSame(cat, table.get(a));
        assertEquals(2, table.size());
    }

    @Test
    void removesTail() {
        ChainedHashTable table = threeEntries();
        assertSame(cat, table.remove(a));
        assertFalse(table.containsKey(a));
        assertSame(dog, table.get(b));
        assertSame(fox, table.get(c));
        assertEquals(2, table.size());
    }

    @Test
    void missingKeyDoesNotShortenChain() {
        ChainedHashTable table = threeEntries();
        assertNull(table.remove(new SampleId("missing", 0)));
        assertEquals(3, table.size());
    }

    @Test
    void supportsSmallestPossibleHashCode() {
        // При сложении с 31 * "A".hashCode() получается Integer.MIN_VALUE.
        SampleId key = new SampleId("A", Integer.MAX_VALUE - 31 * "A".hashCode() + 1);
        assertEquals(Integer.MIN_VALUE, key.hashCode());
        ChainedHashTable table = new ChainedHashTable(7);
        table.put(key, fox);
        assertTrue(table.containsKey(key));
        assertSame(fox, table.remove(key));
        assertEquals(0, table.size());
    }

    @Test
    void rejectsNonPositiveCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new ChainedHashTable(0));
        assertThrows(IllegalArgumentException.class, () -> new ChainedHashTable(-1));
    }

    @Test
    void rejectsNullWithoutChangingSize() {
        ChainedHashTable table = new ChainedHashTable();
        assertThrows(IllegalArgumentException.class, () -> table.put(null, cat));
        assertThrows(IllegalArgumentException.class, () -> table.put(a, null));
        assertThrows(IllegalArgumentException.class, () -> table.get(null));
        assertThrows(IllegalArgumentException.class, () -> table.remove(null));
        assertThrows(IllegalArgumentException.class, () -> table.containsKey(null));
        assertEquals(0, table.size());
    }
}
