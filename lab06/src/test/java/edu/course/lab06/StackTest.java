package edu.course.lab06;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StackTest {
    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushIncreasesSize() {
        Stack<Integer> stack = new Stack<>();
        stack.push(8);
        stack.push(13);
        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
    }

    @Test
    void peekDoesNotRemoveLastElement() {
        Stack<String> stack = new Stack<>();
        stack.push("cat");
        stack.push("dog");
        assertEquals("dog", stack.peek());
        assertEquals("dog", stack.peek());
        assertEquals(2, stack.size());
    }

    @Test
    void popsNumbersInReverseOrder() {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(20);
        stack.push(30);

        assertEquals(30, stack.pop());
        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void popRevealsPreviousTop() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.push("b");
        assertEquals("b", stack.pop());
        assertEquals("a", stack.peek());
        assertEquals(1, stack.size());
    }

    @Test
    void popOnEmptyStackThrows() {
        Stack<Integer> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, () -> stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void peekOnEmptyStackThrows() {
        Stack<String> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, () -> stack.peek());
        assertEquals(0, stack.size());
    }

    @Test
    void rejectsNullWithoutChangingStack() {
        Stack<String> stack = new Stack<>();
        stack.push("cat");
        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertEquals(1, stack.size());
        assertEquals("cat", stack.peek());
    }

    @Test
    void keepsDuplicateValues() {
        Stack<Integer> stack = new Stack<>();
        stack.push(5);
        stack.push(5);
        assertEquals(2, stack.size());
        assertEquals(5, stack.pop());
        assertEquals(5, stack.pop());
    }

    @Test
    void canBeReusedAfterLastPop() {
        Stack<Integer> stack = new Stack<>();
        stack.push(1);
        stack.pop();
        assertTrue(stack.isEmpty());
        stack.push(2);
        assertEquals(2, stack.pop());
    }

    @Test
    void storesDataSamplesWithoutCasts() {
        Stack<DataSample> stack = new Stack<>();
        DataSample sample = new DataSample("S-101", "cat", "camera-1", 128, SampleStatus.READY);
        stack.push(sample);
        DataSample result = stack.pop();
        assertSame(sample, result);
    }
}
