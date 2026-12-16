package edu.course.lab08;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class StatsCalculatorTest {

    @Test
    void computesSumAndAverage() {
        DatasetStats stats = StatsCalculator.compute(new double[]{1, 2, 3, 4});

        assertEquals(10.0, stats.getSum(), 1e-9);
        assertEquals(2.5, stats.getAverage(), 1e-9);
    }

    @Test
    void singleElementAverageIsThatElement() {
        DatasetStats stats = StatsCalculator.compute(new double[]{7});

        assertEquals(7.0, stats.getSum(), 1e-9);
        assertEquals(7.0, stats.getAverage(), 1e-9);
    }

    @Test
    void invalidPartsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> StatsCalculator.compute(null));
        assertThrows(IllegalArgumentException.class, () -> StatsCalculator.compute(new double[0]));
        assertThrows(IllegalArgumentException.class,
                () -> StatsCalculator.compute(new double[]{1, Double.NaN}));
    }

    @Test
    void doesNotChangeInput() {
        double[] input = {1, 2, 3};

        StatsCalculator.compute(input);

        assertArrayEquals(new double[]{1, 2, 3}, input, 0.0);
    }
}