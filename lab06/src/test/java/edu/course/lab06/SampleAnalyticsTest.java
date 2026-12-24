package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {

    @Test
    void countsSamplesByStatus() {
        List<DataSample> samples = List.of(
                new DataSample("S-1", "cat", "cam-1", 64, SampleStatus.READY),
                new DataSample("S-2", "dog", "cam-2", 128, SampleStatus.RAW),
                new DataSample("S-3", "bird", "cam-1", 32, SampleStatus.READY)
        );

        Map<SampleStatus, Integer> counts = SampleAnalytics.countByStatus(samples);

        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(1, counts.get(SampleStatus.RAW));
        assertNull(counts.get(SampleStatus.VALIDATED));
    }

    @Test
    void collectsUniqueSourcesPreservingOrder() {
        List<DataSample> samples = List.of(
                new DataSample("S-1", "cat", "cam-1", 64, SampleStatus.READY),
                new DataSample("S-2", "dog", "cam-2", 128, SampleStatus.RAW),
                new DataSample("S-3", "bird", "cam-1", 32, SampleStatus.VALIDATED)
        );

        Set<String> sources = SampleAnalytics.uniqueSources(samples);

        assertEquals(Set.of("cam-1", "cam-2"), sources);
        assertEquals(List.of("cam-1", "cam-2"), List.copyOf(sources));
    }

    @Test
    void sortsNewListByFeatureCountAndIdWithoutModifyingInput() {
        DataSample s1 = new DataSample("S-10", "cat", "cam-1", 128, SampleStatus.READY);
        DataSample s2 = new DataSample("S-02", "dog", "cam-2", 64, SampleStatus.RAW);
        DataSample s3 = new DataSample("S-01", "bird", "cam-1", 64, SampleStatus.VALIDATED);
        List<DataSample> original = List.of(s1, s2, s3);

        List<DataSample> sorted = SampleAnalytics.sortByFeatureCountAndId(original);

        assertEquals(List.of(s3, s2, s1), sorted);
        assertEquals(List.of(s1, s2, s3), original);
    }

    @Test
    void rejectsNullListOrNullElements() {
        assertThrows(IllegalArgumentException.class, () -> SampleAnalytics.countByStatus(null));
        assertThrows(IllegalArgumentException.class, () -> SampleAnalytics.uniqueSources(java.util.Arrays.asList((DataSample) null)));
    }
}