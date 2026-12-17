package edu.course.lab02;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {

    @Test
    void createsValidSampleChangesStatusAndComputesAverage() {
        DataSample sample = new DataSample("s-1", "cat", SampleStatus.RAW, new double[]{1.0, 2.0, 3.0});

        assertEquals("s-1", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals(SampleStatus.RAW, sample.getStatus());
        assertFalse(sample.isReady());
        assertEquals(2.0, sample.averageFeature(), 1e-9);

        sample.changeStatus(SampleStatus.READY);
        assertTrue(sample.isReady());
        assertEquals(SampleStatus.READY, sample.getStatus());
    }

    @Test
    void rejectsNullOrBlankIdAndLabel() {
        double[] features = {1.0, 2.0};
        assertThrows(IllegalArgumentException.class, () -> new DataSample(null, "cat", SampleStatus.RAW, features));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("   ", "cat", SampleStatus.RAW, features));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("s-1", null, SampleStatus.RAW, features));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("s-1", "", SampleStatus.RAW, features));
    }

    @Test
    void rejectsNullStatusInConstructorAndChangeStatus() {
        double[] features = {1.0};
        assertThrows(IllegalArgumentException.class, () -> new DataSample("s-1", "cat", null, features));

        DataSample sample = new DataSample("s-1", "cat", SampleStatus.RAW, features);
        assertThrows(IllegalArgumentException.class, () -> sample.changeStatus(null));
    }

    @Test
    void rejectsNullEmptyOrNonFiniteFeatures() {
        assertThrows(IllegalArgumentException.class, () -> new DataSample("s-1", "cat", SampleStatus.RAW, null));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("s-1", "cat", SampleStatus.RAW, new double[0]));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("s-1", "cat", SampleStatus.RAW, new double[]{1.0, Double.NaN}));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("s-1", "cat", SampleStatus.RAW, new double[]{Double.POSITIVE_INFINITY}));
    }

    @Test
    void copiesFeaturesToPreventExternalMutation() {
        double[] input = {1.0, 3.0};
        DataSample sample = new DataSample("s-1", "cat", SampleStatus.RAW, input);

        input[0] = 999.0;
        double[] returned = sample.getFeatures();
        returned[1] = -500.0;

        assertArrayEquals(new double[]{1.0, 3.0}, sample.getFeatures(), 1e-9);
        assertEquals(2.0, sample.averageFeature(), 1e-9);
    }
}