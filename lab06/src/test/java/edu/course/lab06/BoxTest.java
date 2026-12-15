package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {

    @Test
    void shouldStoreAndReplaceString() {
        Box<String> stringBox = new Box<>("hello");
        assertEquals("hello", stringBox.get());

        stringBox.set("world");
        assertEquals("world", stringBox.get());

        // Некомпилируемая строка (ошибка типа на этапе компиляции):
        // stringBox.set(123);
    }

    @Test
    void shouldStoreAndReplaceInteger() {
        Box<Integer> intBox = new Box<>(10);
        assertEquals(10, intBox.get());

        intBox.set(42);
        assertEquals(42, intBox.get());
    }
}