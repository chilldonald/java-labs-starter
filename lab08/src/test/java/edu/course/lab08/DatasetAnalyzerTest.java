package edu.course.lab08;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DatasetAnalyzerTest {

    private final DatasetAnalyzer analyzer = new DatasetAnalyzer();

    private static List<double[]> parts() {
        List<double[]> parts = new ArrayList<>();
        parts.add(new double[]{2, 4, 6});
        parts.add(new double[0]);
        parts.add(new double[]{9});
        return parts;
    }

    @Test
    void analyzeCreatesAndClosesOwnExecutor() throws InterruptedException {
        List<TaskResult<DatasetStats>> results = analyzer.analyze(parts(), 2);

        assertEquals(3, results.size());
        assertEquals(12.0, results.get(0).value().getSum(), 1e-9);
        assertEquals(4.0, results.get(0).value().getAverage(), 1e-9);
        assertFalse(results.get(1).isSuccess());
        assertEquals(9.0, results.get(2).value().getSum(), 1e-9);
    }

    @Test
    void analyzeCanBeCalledManyTimes() throws InterruptedException {
        for (int i = 0; i < 20; i++) {
            assertEquals(3, analyzer.analyze(parts(), 2).size());
        }
    }

    @Test
    void sequentialAndConcurrentGiveSameShape() throws InterruptedException {
        List<TaskResult<DatasetStats>> sequential = analyzer.analyzeSequentially(parts());
        List<TaskResult<DatasetStats>> concurrent = analyzer.analyze(parts(), 3);

        assertEquals(sequential.size(), concurrent.size());
        for (int i = 0; i < sequential.size(); i++) {
            assertEquals(sequential.get(i).isSuccess(), concurrent.get(i).isSuccess());
        }
    }

    @Test
    void invalidThreadCountIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> analyzer.analyze(parts(), 0));
    }
}