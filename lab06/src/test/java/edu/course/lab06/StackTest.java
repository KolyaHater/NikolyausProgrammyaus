package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StackTest {

    @Test
    void newStackShouldBeEmpty() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void shouldPushPeekAndPopInLifoOrderForStrings() {
        Stack<String> stack = new Stack<>();
        stack.push("first");
        stack.push("second");
        stack.push("third");

        assertFalse(stack.isEmpty());
        assertEquals(3, stack.size());
        assertEquals("third", stack.peek());
        assertEquals(3, stack.size());

        assertEquals("third", stack.pop());
        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void shouldWorkWithIntegerAndTaskTypes() {
        Stack<Integer> numbers = new Stack<>();
        numbers.push(100);
        numbers.push(200);
        assertEquals(200, numbers.pop());
        assertEquals(100, numbers.pop());

        Stack<Task> tasks = new Stack<>();
        Task task = new Task("T-1", "Setup CI", "devops", 4, TaskStatus.READY);
        tasks.push(task);
        assertEquals(task, tasks.peek());
        assertEquals(task, tasks.pop());
    }

    @Test
    void shouldRejectNullOnPush() {
        Stack<String> stack = new Stack<>();
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
    }

    @Test
    void shouldThrowNoSuchElementWhenPopOrPeekEmptyStack() {
        Stack<Integer> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);
    }
}