package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SampleAnalyticsTest {

    private static Sample sample(String id, String source, int count, SampleStatus status) {
        return new Sample(id, "label", source, count, status);
    }

    private static List<Sample> data() {
        return Arrays.asList(
                sample("S-3", "cam-2", 64, SampleStatus.READY),
                sample("S-1", "cam-1", 128, SampleStatus.PENDING),
                sample("S-2", "cam-1", 64, SampleStatus.READY),
                sample("S-4", "cam-3", 16, SampleStatus.REJECTED));
    }

    @Test
    void countsSamplesByStatus() {
        Map<SampleStatus, Integer> counts = SampleAnalytics.countByStatus(data());

        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(1, counts.get(SampleStatus.PENDING));
        assertEquals(1, counts.get(SampleStatus.REJECTED));
        assertEquals(3, counts.size());
    }

    @Test
    void absentStatusIsNotInMap() {
        List<Sample> onlyReady = Arrays.asList(sample("S-1", "cam", 8, SampleStatus.READY));

        Map<SampleStatus, Integer> counts = SampleAnalytics.countByStatus(onlyReady);

        assertEquals(1, counts.size());
        assertFalse(counts.containsKey(SampleStatus.PENDING));
    }

    @Test
    void countByStatusOfEmptyListIsEmpty() {
        assertTrue(SampleAnalytics.countByStatus(Collections.<Sample>emptyList()).isEmpty());
    }

    @Test
    void uniqueSourcesHaveNoDuplicatesAndKeepFirstSeenOrder() {
        Set<String> sources = SampleAnalytics.uniqueSources(data());

        assertEquals(3, sources.size());
        assertEquals(Arrays.asList("cam-2", "cam-1", "cam-3"), new ArrayList<>(sources));
    }

    @Test
    void sortsByFeatureCountThenById() {
        List<Sample> sorted = SampleAnalytics.sortedByFeatureCountThenId(data());

        assertEquals("S-4", sorted.get(0).getId());
        assertEquals("S-2", sorted.get(1).getId());
        assertEquals("S-3", sorted.get(2).getId());
        assertEquals("S-1", sorted.get(3).getId());
    }

    @Test
    void sortingDoesNotChangeOriginalList() {
        List<Sample> original = new ArrayList<>(data());
        List<String> idsBefore = new ArrayList<>();
        for (Sample s : original) {
            idsBefore.add(s.getId());
        }

        List<Sample> sorted = SampleAnalytics.sortedByFeatureCountThenId(original);

        assertNotSame(original, sorted);
        List<String> idsAfter = new ArrayList<>();
        for (Sample s : original) {
            idsAfter.add(s.getId());
        }
        assertEquals(idsBefore, idsAfter);
    }

    @Test
    void sortingHandlesEmptyList() {
        assertTrue(SampleAnalytics.sortedByFeatureCountThenId(new ArrayList<Sample>()).isEmpty());
    }

    @Test
    void nullInputIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> SampleAnalytics.countByStatus(null));
        assertThrows(IllegalArgumentException.class, () -> SampleAnalytics.uniqueSources(null));
        assertThrows(IllegalArgumentException.class,
                () -> SampleAnalytics.sortedByFeatureCountThenId(null));
    }
}