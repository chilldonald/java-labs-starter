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
        requireArguments(inputs, function);
        List<TaskResult<R>> results = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            try {
                results.add(TaskResult.success(i, function.apply(inputs.get(i))));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                results.add(TaskResult.failure(i, e));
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
        requireArguments(inputs, function);
        if (executor == null) {
            throw new IllegalArgumentException("executor не должен быть null");
        }
        List<Future<R>> futures = new ArrayList<>();
        try {
            for (T input : inputs) {
                Callable<R> task = () -> function.apply(input);
                futures.add(executor.submit(task));
            }
            List<TaskResult<R>> results = new ArrayList<>();
            for (int i = 0; i < futures.size(); i++) {
                try {
                    results.add(TaskResult.success(i, futures.get(i).get()));
                } catch (ExecutionException e) {
                    results.add(TaskResult.failure(i, e.getCause()));
                }
            }
            return results;
        } catch (InterruptedException e) {
            cancelAll(futures);
            throw e;
        } catch (RuntimeException e) {
            cancelAll(futures);
            throw e;
        }
    }

    private static <V> void cancelAll(List<Future<V>> futures) {
        for (Future<V> future : futures) {
            future.cancel(true);
        }
    }

    private void requireArguments(List<T> inputs, TaskFunction<T, R> function) {
        if (inputs == null) {
            throw new IllegalArgumentException("inputs не должен быть null");
        }
        if (function == null) {
            throw new IllegalArgumentException("function не должна быть null");
        }
    }
}