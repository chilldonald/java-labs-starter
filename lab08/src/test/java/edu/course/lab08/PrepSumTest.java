package edu.course.lab08;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.Test;

class PrepSumTest {

    @Test
    void resultsKeepSubmissionOrder() throws InterruptedException, ExecutionException {
        assertEquals(List.of(10, 20, 30), PrepSum.runThreeTasks());
    }

    @Test
    void methodCanBeCalledRepeatedly() throws InterruptedException, ExecutionException {
        assertEquals(PrepSum.runThreeTasks(), PrepSum.runThreeTasks());
    }
}