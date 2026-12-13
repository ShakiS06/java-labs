package edu.course.lab06;

import java.util.ArrayDeque;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StackComparisonTest {
    private final Stack<Integer> stack = new Stack<>();
    private final ArrayDeque<Integer> deque = new ArrayDeque<>();

    @Test
    void bothReturnLastAddedElementFirst() {
        for (int value : new int[]{10, 20, 30}) {
            stack.push(value);
            deque.push(value);
        }
        assertEquals(deque.peek(), stack.peek());
        assertEquals(deque.pop(), stack.pop());
        assertEquals(deque.size(), stack.size());
    }

    @Test
    void emptyPopThrowsInBothImplementations() {
        assertThrows(NoSuchElementException.class, () -> stack.pop());
        assertThrows(NoSuchElementException.class, () -> deque.pop());
    }

    @Test
    void emptyPeekHasDifferentContracts() {
        assertThrows(NoSuchElementException.class, () -> stack.peek());
        assertNull(deque.peek());
        assertThrows(NoSuchElementException.class, () -> deque.getFirst());
    }

    @Test
    void bothRejectNull() {
        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertThrows(NullPointerException.class, () -> deque.push(null));
    }

    @Test
    void bothPreserveOrderWhenStorageGrows() {
        for (int i = 0; i < 1000; i++) {
            stack.push(i);
            deque.push(i);
        }
        while (!deque.isEmpty()) {
            assertEquals(deque.pop(), stack.pop());
        }
        assertTrue(stack.isEmpty());
    }

    @Test
    void alternatingOperationsAgree() {
        for (int i = 1; i <= 100; i++) {
            stack.push(i);
            deque.push(i);
            if (i % 3 == 0) {
                assertEquals(deque.pop(), stack.pop());
            }
            assertEquals(deque.peek(), stack.peek());
            assertEquals(deque.size(), stack.size());
        }
    }
}
