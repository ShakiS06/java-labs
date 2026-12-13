package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleRegistryTest {
    private final SampleRegistry registry = new SampleRegistry();
    private final SampleId key = new SampleId("images", 7);
    private final DataSample cat = new DataSample("cat", new double[]{2, 4, 6});
    private final DataSample dog = new DataSample("dog", new double[]{1, 3, 5});

    @Test
    void startsEmpty() {
        assertEquals(0, registry.size());
        assertFalse(registry.containsKey(key));
        assertNull(registry.get(key));
    }

    @Test
    void firstInsertionReturnsNull() {
        assertNull(registry.put(key, cat));
        assertTrue(registry.containsKey(key));
        assertEquals(1, registry.size());
    }

    @Test
    void findsValueByEqualKey() {
        SampleId copy = new SampleId("images", 7);
        registry.put(key, cat);

        assertNotSame(key, copy);
        assertTrue(registry.containsKey(copy));
        assertSame(cat, registry.get(copy));
    }

    @Test
    void replacesValueForEqualKeyWithoutIncreasingSize() {
        registry.put(key, cat);

        DataSample old = registry.put(new SampleId("images", 7), dog);

        assertSame(cat, old);
        assertSame(dog, registry.get(key));
        assertEquals(1, registry.size());
    }

    @Test
    void collisionKeepsBothValues() {
        // У строк "Aa" и "BB" совпадают хеш-коды в Java.
        SampleId a = new SampleId("Aa", 7);
        SampleId b = new SampleId("BB", 7);
        assertNotEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        registry.put(a, cat);
        registry.put(b, dog);

        assertEquals(2, registry.size());
        assertSame(cat, registry.get(new SampleId("Aa", 7)));
        assertSame(dog, registry.get(new SampleId("BB", 7)));
    }

    @Test
    void removingOneCollidingKeyPreservesTheOther() {
        SampleId a = new SampleId("Aa", 7);
        SampleId b = new SampleId("BB", 7);
        registry.put(a, cat);
        registry.put(b, dog);
        assertSame(cat, registry.remove(new SampleId("Aa", 7)));
        assertSame(dog, registry.get(b));
        assertEquals(1, registry.size());
    }

    @Test
    void removesByEqualKey() {
        registry.put(key, cat);
        assertSame(cat, registry.remove(new SampleId("images", 7)));
        assertFalse(registry.containsKey(key));
        assertNull(registry.get(key));
        assertEquals(0, registry.size());
    }

    @Test
    void removingMissingKeyDoesNotChangeSize() {
        registry.put(key, cat);
        assertNull(registry.remove(new SampleId("images", 8)));
        assertEquals(1, registry.size());
        assertSame(cat, registry.get(key));
    }

    @Test
    void rejectsNullKeys() {
        assertThrows(IllegalArgumentException.class, () -> registry.put(null, cat));
        assertThrows(IllegalArgumentException.class, () -> registry.get(null));
        assertThrows(IllegalArgumentException.class, () -> registry.remove(null));
        assertThrows(IllegalArgumentException.class, () -> registry.containsKey(null));
    }

    @Test
    void failedReplacementKeepsOriginalValue() {
        registry.put(key, cat);
        assertThrows(IllegalArgumentException.class, () -> registry.put(key, null));
        assertSame(cat, registry.get(key));
        assertEquals(1, registry.size());
    }
}
