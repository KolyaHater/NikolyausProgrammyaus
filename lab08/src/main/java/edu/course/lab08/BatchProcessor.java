package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        List<TaskResult<R>> results = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            try {
                R value = function.apply(inputs.get(i));
                results.add(TaskResult.success(i, value));
            } catch (Exception e) {
                results.add(TaskResult.failure(i, e));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        List<Callable<TaskResult<R>>> callables = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            final int index = i;
            final T input = inputs.get(i);
            callables.add(() -> {
                try {
                    R value = function.apply(input);
                    return TaskResult.success(index, value);
                } catch (Exception e) {
                    return TaskResult.failure(index, e);
                }
            });
        }
        List<Future<TaskResult<R>>> futures = executor.invokeAll(callables);
        List<TaskResult<R>> results = new ArrayList<>();
        for (Future<TaskResult<R>> future : futures) {
            try {
                results.add(future.get());
            } catch (ExecutionException e) {
                throw new RuntimeException("Unexpected execution exception", e);
            }
        }
        return results;
    }
}