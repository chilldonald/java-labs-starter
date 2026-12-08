package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BoxTest {

    @Test
    void stringBoxStoresAndReplacesValue() {
        Box<String> box = new Box<>("hello");
        assertEquals("hello", box.get());

        box.set("world");
        assertEquals("world", box.get());
        // не компилируется: box.set(42);
    }

    @Test
    void integerBoxStoresAndReplacesValue() {
        Box<Integer> box = new Box<>(10);
        assertEquals(10, box.get());

        box.set(20);
        assertEquals(20, box.get());
    }
}