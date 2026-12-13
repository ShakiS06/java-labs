package edu.course.lab06;

import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Вершина стека — последний элемент списка. */
public final class Stack<T> {
    private final ArrayList<T> elements = new ArrayList<>();

    public void push(T value) {
        Objects.requireNonNull(value, "В стек нельзя положить null");
        elements.add(value);
    }

    public T pop() {
        checkNotEmpty();
        return elements.remove(elements.size() - 1);
    }

    public T peek() {
        checkNotEmpty();
        return elements.get(elements.size() - 1);
    }

    public int size() {
        return elements.size();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    private void checkNotEmpty() {
        if (isEmpty()) {
            throw new NoSuchElementException("Стек пуст");
        }
    }
}
