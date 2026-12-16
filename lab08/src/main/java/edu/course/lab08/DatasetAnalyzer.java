package edu.course.lab08;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DatasetAnalyzer {

    private final BatchProcessor<double[], DatasetStats> processor = new BatchProcessor<>();

    public List<TaskResult<DatasetStats>> analyzeSequentially(List<double[]> parts) {
        return processor.processSequentially(parts, StatsCalculator::compute);
    }

    public List<TaskResult<DatasetStats>> analyze(List<double[]> parts, int threads)
            throws InterruptedException {
        if (threads <= 0) {
            throw new IllegalArgumentException("threads должен быть положительным");
        }
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            return processor.processConcurrently(parts, StatsCalculator::compute, executor);
        } finally {
            executor.shutdown();
        }
    }
}