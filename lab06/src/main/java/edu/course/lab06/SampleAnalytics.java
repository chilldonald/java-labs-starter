package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SampleAnalytics {

    private static final Comparator<Sample> BY_FEATURES_THEN_ID =
            Comparator.comparingInt(Sample::getFeatureCount)
                    .thenComparing(Sample::getId);

    private SampleAnalytics() {
    }

    public static Map<SampleStatus, Integer> countByStatus(List<Sample> samples) {
        requireNotNull(samples);
        Map<SampleStatus, Integer> result = new EnumMap<>(SampleStatus.class);
        for (Sample sample : samples) {
            SampleStatus status = sample.getStatus();
            result.put(status, result.getOrDefault(status, 0) + 1);
        }
        return result;
    }

    public static Set<String> uniqueSources(List<Sample> samples) {
        requireNotNull(samples);
        Set<String> result = new LinkedHashSet<>();
        for (Sample sample : samples) {
            result.add(sample.getSource());
        }
        return result;
    }

    public static List<Sample> sortedByFeatureCountThenId(List<Sample> samples) {
        requireNotNull(samples);
        List<Sample> copy = new ArrayList<>(samples);
        copy.sort(BY_FEATURES_THEN_ID);
        return copy;
    }

    private static void requireNotNull(List<Sample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("samples не должен быть null");
        }
    }
}