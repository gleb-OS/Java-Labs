package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SampleFileLoader {
    private static final String EXPECTED_HEADER = "id;label;source;featureCount;status";
    private static final int EXPECTED_COLUMNS = 5;

    public LoadResult load(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("path must not be null");
        }

        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null || !EXPECTED_HEADER.equals(header.trim())) {
                errors.add(new ValidationError(1, "header", "Expected header: " + EXPECTED_HEADER));
                return new LoadResult(samples, errors);
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                parseLine(line, lineNumber, samples, errors);
            }
        } catch (IOException cause) {
            throw new DataLoadingException("Cannot read " + path, cause);
        }

        return new LoadResult(samples, errors);
    }

    private void parseLine(
            String line,
            int lineNumber,
            List<DataSample> samples,
            List<ValidationError> errors
    ) {
        String[] parts = line.split(";", -1);
        if (parts.length != EXPECTED_COLUMNS) {
            errors.add(new ValidationError(
                    lineNumber,
                    "columns",
                    "Expected " + EXPECTED_COLUMNS + " columns, got " + parts.length
            ));
            return;
        }

        String id = parts[0].trim();
        String label = parts[1].trim();
        String source = parts[2].trim();
        String featureCountRaw = parts[3].trim();
        String statusRaw = parts[4].trim();

        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "id must not be blank"));
            return;
        }
        if (label.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "label", "label must not be blank"));
            return;
        }
        if (source.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "source", "source must not be blank"));
            return;
        }

        int featureCount;
        try {
            featureCount = Integer.parseInt(featureCountRaw);
        } catch (NumberFormatException e) {
            errors.add(new ValidationError(lineNumber, "featureCount", "Invalid integer: " + featureCountRaw));
            return;
        }

        SampleStatus status;
        try {
            status = SampleStatus.valueOf(statusRaw);
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "status", "Unknown status: " + statusRaw));
            return;
        }

        try {
            samples.add(new DataSample(id, label, source, featureCount, status));
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "featureCount", e.getMessage()));
        }
    }
}