package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoxTest {
    @Test
    void stringBoxStoresText() {
        Box<String> box = new Box<>("кошка");
        String text = box.get();
        assertEquals("кошка", text);
        // box.set(42);  // Ошибка компиляции. Box<String> принимает только строки.
    }

    @Test
    void stringBoxReplacesText() {
        Box<String> box = new Box<>("кошка");
        box.set("лиса");
        assertEquals("лиса", box.get());
    }

    @Test
    void integerBoxStoresAndUpdatesNumber() {
        Box<Integer> box = new Box<>(10);
        box.set(box.get() + 5);
        int result = box.get();
        assertEquals(15, result);
    }

    @Test
    void eachBoxHasItsOwnValue() {
        Box<Integer> first = new Box<>(1);
        Box<Integer> second = new Box<>(2);
        first.set(7);
        assertEquals(7, first.get());
        assertEquals(2, second.get());
    }
}
