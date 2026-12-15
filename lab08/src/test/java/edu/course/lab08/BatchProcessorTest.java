package edu.course.lab08;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private BatchProcessor<Integer, Integer> processor;
    private ExecutorService executor;

    @BeforeEach
    void setUp() {
        processor = new BatchProcessor<>();
        executor = Executors.newFixedThreadPool(4);
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
    }

    @Test
    void testSequentialSuccess() {
        List<Integer> inputs = List.of(1, 2, 3, 4, 5);
        TaskFunction<Integer, Integer> square = x -> x * x;

        List<TaskResult<Integer>> results = processor.processSequentially(inputs, square);

        assertEquals(5, results.size());
        for (int i = 0; i < results.size(); i++) {
            assertTrue(results.get(i).isSuccess());
            assertEquals(i, results.get(i).index());
            assertEquals(inputs.get(i) * inputs.get(i), results.get(i).value());
        }
    }

    @Test
    void testSequentialWithErrors() {
        List<Integer> inputs = List.of(10, 0, 20, 0, 30);
        TaskFunction<Integer, Integer> divide = x -> 100 / x;

        List<TaskResult<Integer>> results = processor.processSequentially(inputs, divide);

        assertEquals(5, results.size());
        assertTrue(results.get(0).isSuccess());
        assertEquals(10, results.get(0).value());
        assertFalse(results.get(1).isSuccess());
        assertNotNull(results.get(1).error());
        assertTrue(results.get(1).error() instanceof ArithmeticException);
        assertTrue(results.get(2).isSuccess());
        assertEquals(5, results.get(2).value());
        assertFalse(results.get(3).isSuccess());
        assertTrue(results.get(4).isSuccess());
        assertEquals(3, results.get(4).value());
    }

    @Test
    void testSequentialEmpty() {
        List<TaskResult<Integer>> results = processor.processSequentially(
                List.of(), x -> x);
        assertTrue(results.isEmpty());
    }

    @Test
    void testConcurrentSuccess() throws InterruptedException {
        List<Integer> inputs = List.of(1, 2, 3, 4, 5);
        TaskFunction<Integer, Integer> square = x -> x * x;

        List<TaskResult<Integer>> results = processor.processConcurrently(inputs, square, executor);

        assertEquals(5, results.size());
        for (int i = 0; i < results.size(); i++) {
            assertTrue(results.get(i).isSuccess());
            assertEquals(i, results.get(i).index());
            assertEquals(inputs.get(i) * inputs.get(i), results.get(i).value());
        }
    }

    @Test
    void testConcurrentWithErrors() throws InterruptedException {
        List<Integer> inputs = List.of(10, 0, 20, 0, 30);
        TaskFunction<Integer, Integer> divide = x -> 100 / x;

        List<TaskResult<Integer>> results = processor.processConcurrently(inputs, divide, executor);

        assertEquals(5, results.size());
        assertTrue(results.get(0).isSuccess());
        assertEquals(10, results.get(0).value());
        assertFalse(results.get(1).isSuccess());
        assertNotNull(results.get(1).error());
        assertTrue(results.get(1).error() instanceof ArithmeticException);
        assertTrue(results.get(2).isSuccess());
        assertEquals(5, results.get(2).value());
        assertFalse(results.get(3).isSuccess());
        assertTrue(results.get(4).isSuccess());
        assertEquals(3, results.get(4).value());
    }

    @Test
    void testConcurrentEmpty() throws InterruptedException {
        List<TaskResult<Integer>> results = processor.processConcurrently(
                List.of(), x -> x, executor);
        assertTrue(results.isEmpty());
    }

    @Test
    void testConcurrentOrderPreserved() throws InterruptedException {
        List<Integer> inputs = List.of(100, 200, 300, 400, 500);
        TaskFunction<Integer, Integer> slowSquare = x -> {
            Thread.sleep(10);
            return x * x;
        };

        List<TaskResult<Integer>> results = processor.processConcurrently(inputs, slowSquare, executor);

        assertEquals(5, results.size());
        for (int i = 0; i < results.size(); i++) {
            assertEquals(i, results.get(i).index());
            assertEquals(inputs.get(i) * inputs.get(i), results.get(i).value());
        }
    }

    @Test
    void testExecutorNotShutdown() throws InterruptedException {
        List<Integer> inputs = List.of(1, 2, 3);
        TaskFunction<Integer, Integer> identity = x -> x;

        processor.processConcurrently(inputs, identity, executor);

        assertFalse(executor.isShutdown());
        assertFalse(executor.isTerminated());
    }
}