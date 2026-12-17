package edu.course.lab04;

import java.util.Arrays;

public final class DataSample {
    private final String label;
    private final double[] features;

    public DataSample(String label, double[] features) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label must not be null or blank");
        }
        if (features == null || features.length == 0) {
            throw new IllegalArgumentException("features must not be null or empty");
        }
        this.label = label;
        this.features = Arrays.copyOf(features, features.length);
    }

    public String getLabel() {
        return label;
    }

    public double[] getFeatures() {
        return Arrays.copyOf(features, features.length);
    }
}