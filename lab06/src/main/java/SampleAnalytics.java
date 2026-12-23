package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SampleAnalytics {

    private SampleAnalytics() {
    }

    public static Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        validateList(samples);
        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (DataSample sample : samples) {
            SampleStatus status = sample.getStatus();
            counts.put(status, counts.getOrDefault(status, 0) + 1);
        }
        return counts;
    }

    public static Set<String> uniqueSources(List<DataSample> samples) {
        validateList(samples);
        Set<String> sources = new LinkedHashSet<>();
        for (DataSample sample : samples) {
            sources.add(sample.getSource());
        }
        return sources;
    }

    public static List<DataSample> sortByFeatureCountAndId(List<DataSample> samples) {
        validateList(samples);
        List<DataSample> sorted = new ArrayList<>(samples);
        sorted.sort(
                Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(DataSample::getId)
        );
        return sorted;
    }

    private static void validateList(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("samples must not be null");
        }
        for (DataSample sample : samples) {
            if (sample == null) {
                throw new IllegalArgumentException("samples must not contain null elements");
            }
        }
    }
}