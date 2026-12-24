package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoxTest {

    @Test
    void storesAndUpdatesStringWithoutCasts() {
        Box<String> box = new Box<>("hello");
        assertEquals("hello", box.get());

        box.set("world");
        assertEquals("world", box.get());

        // Некомпилируемая строка (ошибка типа на этапе компиляции):
        // box.set(123);
    }

    @Test
    void storesAndUpdatesIntegerWithoutCasts() {
        Box<Integer> box = new Box<>(10);
        assertEquals(10, box.get());

        box.set(25);
        assertEquals(25, box.get());
    }
}