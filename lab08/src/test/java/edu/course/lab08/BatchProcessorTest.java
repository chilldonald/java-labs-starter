package edu.course.lab08;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicReference;

class BatchProcessorTest {

    private final BatchProcessor<double[], DatasetStats> processor = new BatchProcessor<>();
    private final TaskFunction<double[], DatasetStats> stats = StatsCalculator::compute;

    private static List<double[]> parts() {
        List<double[]> parts = new ArrayList<>();
        parts.add(new double[]{1, 2, 3});
        parts.add(new double[]{10, 20});
        parts.add(new double[]{5});
        return parts;
    }

    private static void assertStats(TaskResult<DatasetStats> result, double sum, double average) {
        assertTrue(result.isSuccess());
        assertEquals(sum, result.value().getSum(), 1e-9);
        assertEquals(average, result.value().getAverage(), 1e-9);
    }

    @Test
    void sequentialEmptyInputGivesEmptyResult() {
        assertTrue(processor.processSequentially(new ArrayList<>(), stats).isEmpty());
    }

    @Test
    void sequentialComputesAllPartsInOrder() {
        List<TaskResult<DatasetStats>> results = processor.processSequentially(parts(), stats);

        assertEquals(3, results.size());
        assertStats(results.get(0), 6, 2);
        assertStats(results.get(1), 30, 15);
        assertStats(results.get(2), 5, 5);
        for (int i = 0; i < results.size(); i++) {
            assertEquals(i, results.get(i).index());
        }
    }

    @Test
    void sequentialErrorDoesNotRemoveOtherResults() {
        List<double[]> input = parts();
        input.add(1, new double[0]);

        List<TaskResult<DatasetStats>> results = processor.processSequentially(input, stats);

        assertEquals(4, results.size());
        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertTrue(results.get(1).error() instanceof IllegalArgumentException);
        assertEquals(1, results.get(1).index());
        assertTrue(results.get(2).isSuccess());
        assertTrue(results.get(3).isSuccess());
    }

    @Test
    void sequentialDoesNotChangeInput() {
        List<double[]> input = parts();
        List<double[]> before = new ArrayList<>(input);
        double[] firstCopy = input.get(0).clone();

        processor.processSequentially(input, stats);

        assertEquals(before, input);
        assertArrayEquals(firstCopy, input.get(0), 0.0);
    }

    @Test
    void sequentialRejectsNullArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.processSequentially(null, stats));
        assertThrows(IllegalArgumentException.class,
                () -> processor.processSequentially(parts(), null));
    }

    @Test
    void concurrentEmptyInputGivesEmptyResult() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(new ArrayList<>(), stats, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentComputesAllPartsInOrder() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<DatasetStats>> results =
                    processor.processConcurrently(parts(), stats, executor);

            assertEquals(3, results.size());
            assertStats(results.get(0), 6, 2);
            assertStats(results.get(1), 30, 15);
            assertStats(results.get(2), 5, 5);
            for (int i = 0; i < results.size(); i++) {
                assertEquals(i, results.get(i).index());
            }
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentMatchesSequentialResults() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<DatasetStats>> sequential = processor.processSequentially(parts(), stats);
            List<TaskResult<DatasetStats>> concurrent =
                    processor.processConcurrently(parts(), stats, executor);

            assertEquals(sequential.size(), concurrent.size());
            for (int i = 0; i < sequential.size(); i++) {
                assertEquals(sequential.get(i).value().getSum(), concurrent.get(i).value().getSum(), 1e-9);
                assertEquals(sequential.get(i).value().getAverage(),
                        concurrent.get(i).value().getAverage(), 1e-9);
            }
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentKeepsInputOrderWhenFirstTaskFinishesLast() throws InterruptedException {
        CountDownLatch secondFinished = new CountDownLatch(1);
        BatchProcessor<Integer, Integer> intProcessor = new BatchProcessor<>();
        TaskFunction<Integer, Integer> function = value -> {
            if (value == 0) {
                if (!secondFinished.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Вторая задача не завершилась");
                }
            } else {
                secondFinished.countDown();
            }
            return value * 10;
        };
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results =
                    intProcessor.processConcurrently(List.of(0, 1), function, executor);

            assertEquals(2, results.size());
            assertEquals(0, results.get(0).value());
            assertEquals(10, results.get(1).value());
            assertEquals(0, results.get(0).index());
            assertEquals(1, results.get(1).index());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentErrorDoesNotRemoveOtherResults() throws InterruptedException {
        List<double[]> input = parts();
        input.add(1, null);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<DatasetStats>> results =
                    processor.processConcurrently(input, stats, executor);

            assertEquals(4, results.size());
            assertTrue(results.get(0).isSuccess());
            assertFalse(results.get(1).isSuccess());
            assertTrue(results.get(1).error() instanceof IllegalArgumentException);
            assertTrue(results.get(2).isSuccess());
            assertTrue(results.get(3).isSuccess());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentRejectsNonFiniteNumbers() throws InterruptedException {
        List<double[]> input = new ArrayList<>();
        input.add(new double[]{1, Double.NaN});
        input.add(new double[]{1, Double.POSITIVE_INFINITY});
        input.add(new double[]{4});
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<DatasetStats>> results =
                    processor.processConcurrently(input, stats, executor);

            assertFalse(results.get(0).isSuccess());
            assertFalse(results.get(1).isSuccess());
            assertTrue(results.get(2).isSuccess());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentDoesNotChangeInput() throws InterruptedException {
        List<double[]> input = parts();
        List<double[]> before = new ArrayList<>(input);
        double[] firstCopy = input.get(0).clone();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(input, stats, executor);
        } finally {
            executor.shutdown();
        }

        assertEquals(before, input);
        assertArrayEquals(firstCopy, input.get(0), 0.0);
    }

    @Test
    void processorDoesNotShutDownExecutorAndOwnerDoes() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(parts(), stats, executor);

            assertFalse(executor.isShutdown());

            processor.processConcurrently(parts(), stats, executor);
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
        }

        assertTrue(executor.isShutdown());
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
    }

    @Test
    void concurrentRejectsNullArguments() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            assertThrows(IllegalArgumentException.class,
                    () -> processor.processConcurrently(null, stats, executor));
            assertThrows(IllegalArgumentException.class,
                    () -> processor.processConcurrently(parts(), null, executor));
            assertThrows(IllegalArgumentException.class,
                    () -> processor.processConcurrently(parts(), stats, null));
        } finally {
            executor.shutdown();
        }
    }
    @Test
    void interruptionCancelsRunningTaskAndIsNotSwallowed() throws Exception {
        BatchProcessor<Integer, Integer> intProcessor = new BatchProcessor<>();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch taskInterrupted = new CountDownLatch(1);
        AtomicReference<Throwable> thrown = new AtomicReference<>();
        TaskFunction<Integer, Integer> blocking = value -> {
            started.countDown();
            try {
                new CountDownLatch(1).await();
            } catch (InterruptedException e) {
                taskInterrupted.countDown();
                throw e;
            }
            return value;
        };
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Thread caller = new Thread(() -> {
                try {
                    intProcessor.processConcurrently(List.of(1), blocking, executor);
                } catch (InterruptedException e) {
                    thrown.set(e);
                }
            });
            caller.start();
            assertTrue(started.await(5, TimeUnit.SECONDS));

            caller.interrupt();
            caller.join(5000);

            assertFalse(caller.isAlive());
            assertTrue(thrown.get() instanceof InterruptedException);
            assertTrue(taskInterrupted.await(5, TimeUnit.SECONDS));
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void interruptionCancelsQueuedTasksThatNeverStart() throws Exception {
        BatchProcessor<Integer, Integer> intProcessor = new BatchProcessor<>();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        java.util.concurrent.atomic.AtomicInteger executed =
                new java.util.concurrent.atomic.AtomicInteger();
        AtomicReference<Throwable> thrown = new AtomicReference<>();
        TaskFunction<Integer, Integer> function = value -> {
            executed.incrementAndGet();
            started.countDown();
            release.await();
            return value;
        };
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Thread caller = new Thread(() -> {
                try {
                    intProcessor.processConcurrently(List.of(1, 2, 3), function, executor);
                } catch (InterruptedException e) {
                    thrown.set(e);
                }
            });
            caller.start();
            assertTrue(started.await(5, TimeUnit.SECONDS));

            caller.interrupt();
            caller.join(5000);

            assertTrue(thrown.get() instanceof InterruptedException);
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
            assertEquals(1, executed.get());
        } finally {
            executor.shutdownNow();
        }
    }
}