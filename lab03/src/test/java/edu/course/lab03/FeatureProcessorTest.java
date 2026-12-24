package edu.course.lab03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FeatureProcessorTest {

    @Test
    void minMaxNormalizesVectorWithoutModifyingInput() {
        NormalizationStrategy strategy = new MinMaxNormalization();
        double[] input = {10.0, 20.0, 30.0};

        double[] result = strategy.normalize(input);

        assertArrayEquals(new double[]{0.0, 0.5, 1.0}, result, 1e-9);
        assertArrayEquals(new double[]{10.0, 20.0, 30.0}, input, 1e-9);
    }

    @Test
    void minMaxHandlesConstantVectorAndInvalidInput() {
        NormalizationStrategy strategy = new MinMaxNormalization();

        assertArrayEquals(new double[]{0.0, 0.0}, strategy.normalize(new double[]{5.0, 5.0}), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> strategy.normalize(null));
        assertThrows(IllegalArgumentException.class, () -> strategy.normalize(new double[0]));
        assertThrows(IllegalArgumentException.class, () -> strategy.normalize(new double[]{1.0, Double.NaN}));
    }

    @Test
    void meanCenteringNormalizesVectorWithoutModifyingInput() {
        NormalizationStrategy strategy = new MeanCenteringNormalization();
        double[] input = {2.0, 4.0, 6.0};

        double[] result = strategy.normalize(input);

        assertArrayEquals(new double[]{-2.0, 0.0, 2.0}, result, 1e-9);
        assertArrayEquals(new double[]{2.0, 4.0, 6.0}, input, 1e-9);
    }

    @Test
    void meanCenteringRejectsInvalidInput() {
        NormalizationStrategy strategy = new MeanCenteringNormalization();

        assertThrows(IllegalArgumentException.class, () -> strategy.normalize(null));
        assertThrows(IllegalArgumentException.class, () -> strategy.normalize(new double[0]));
        assertThrows(IllegalArgumentException.class, () -> strategy.normalize(new double[]{Double.POSITIVE_INFINITY}));
    }

    @Test
    void featureProcessorAllowsReplacingStrategyWithoutChangingProcessor() {
        double[] input = {2.0, 4.0, 6.0};

        FeatureProcessor minMaxProcessor = new FeatureProcessor(new MinMaxNormalization());
        FeatureProcessor meanCenterProcessor = new FeatureProcessor(new MeanCenteringNormalization());

        assertArrayEquals(new double[]{0.0, 0.5, 1.0}, minMaxProcessor.process(input), 1e-9);
        assertArrayEquals(new double[]{-2.0, 0.0, 2.0}, meanCenterProcessor.process(input), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new FeatureProcessor(null));
    }
}