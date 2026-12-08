package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.*;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushMakesStackNonEmpty() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        assertFalse(stack.isEmpty());
        assertEquals(1, stack.size());
    }

    @Test
    void peekReturnsTopWithoutRemoving() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.push("b");

        assertEquals("b", stack.peek());
        assertEquals(2, stack.size());
    }

    @Test
    void popReturnsElementsInReverseOrder() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.push("b");
        stack.push("c");

        assertEquals("c", stack.pop());
        assertEquals("b", stack.pop());
        assertEquals("a", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void worksWithIntegerWithoutCasts() {
        Stack<Integer> stack = new Stack<>();
        stack.push(1);
        stack.push(2);

        int top = stack.pop();
        assertEquals(2, top);
        assertEquals(1, stack.peek());
    }

    @Test
    void worksWithCustomType() {
        Stack<Sample> stack = new Stack<>();
        Sample s = new Sample("S-1", "cat", "cam", 16, SampleStatus.READY);
        stack.push(s);

        assertSame(s, stack.pop());
    }

    @Test
    void popOnEmptyStackThrows() {
        assertThrows(NoSuchElementException.class, () -> new Stack<String>().pop());
    }

    @Test
    void peekOnEmptyStackThrows() {
        assertThrows(NoSuchElementException.class, () -> new Stack<String>().peek());
    }

    @Test
    void pushNullIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Stack<String>().push(null));
    }

    @Test
    void stackIsReusableAfterBecomingEmpty() {
        Stack<String> stack = new Stack<>();
        stack.push("a");
        stack.pop();
        stack.push("b");

        assertEquals("b", stack.peek());
        assertEquals(1, stack.size());
    }
}