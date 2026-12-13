package edu.course.lab04;

import java.util.HashMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MutableKeyExperimentTest {
    // Намеренно изменяемый ключ существует только в этом учебном тесте.
    private static final class MutableKey {
        private int number;

        private MutableKey(int number) {
            this.number = number;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof MutableKey)) {
                return false;
            }
            MutableKey key = (MutableKey) other;
            return number == key.number;
        }

        @Override
        public int hashCode() {
            return number;
        }
    }

    @Test
    void changingKeyCanBreakLookup() {
        HashMap<MutableKey, String> map = new HashMap<>();
        MutableKey key = new MutableKey(1);
        map.put(key, "cat");
        assertEquals("cat", map.get(key));

        // На этой реализации HashMap ключ после смены хеша не находится.
        key.number = 2;
        assertNull(map.get(key));
        assertEquals(1, map.size());

        // Возвращаем первоначальное значение, чтобы подтвердить причину.
        key.number = 1;
        assertEquals("cat", map.get(key));
    }
}
