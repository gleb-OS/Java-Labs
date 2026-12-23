package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SampleFileLoaderTest {

    @TempDir
    Path tempDir;

    private final SampleFileLoader loader = new SampleFileLoader();

    @Test
    void loadsValidFile() throws IOException {
        Path file = tempDir.resolve("valid.csv");
        Files.write(file, List.of(
                "id;label;source;featureCount;status",
                "S-101;cat;camera-1;128;READY",
                "S-102;dog;camera-2;64;RAW"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getSamples().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
        assertEquals(128, result.getSamples().get(0).getFeatureCount());
        assertEquals(SampleStatus.READY, result.getSamples().get(0).getStatus());
    }

    @Test
    void loadsUnicodeAndCyrillicText() throws IOException {
        Path file = tempDir.resolve("unicode.csv");
        Files.write(file, List.of(
                "id;label;source;featureCount;status",
                "S-201;кошка;камера-юг;256;VALIDATED"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(1, result.getSamples().size());
        assertEquals("кошка", result.getSamples().get(0).getLabel());
        assertEquals("камера-юг", result.getSamples().get(0).getSource());
    }

    @Test
    void recordsErrorForBlankField() throws IOException {
        Path file = tempDir.resolve("blank-field.csv");
        Files.write(file, List.of(
                "id;label;source;featureCount;status",
                "S-101;;camera-1;128;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("label", result.getErrors().get(0).getField());
    }

    @Test
    void recordsErrorForInvalidNumberAndNonPositiveCount() throws IOException {
        Path file = tempDir.resolve("bad-number.csv");
        Files.write(file, List.of(
                "id;label;source;featureCount;status",
                "S-101;cat;camera-1;abc;READY",
                "S-102;dog;camera-2;0;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(2, result.getErrors().size());
        assertEquals("featureCount", result.getErrors().get(0).getField());
        assertEquals("featureCount", result.getErrors().get(1).getField());
    }

    @Test
    void recordsErrorForUnknownStatus() throws IOException {
        Path file = tempDir.resolve("bad-status.csv");
        Files.write(file, List.of(
                "id;label;source;featureCount;status",
                "S-101;cat;camera-1;128;ARCHIVED"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void recordsErrorForWrongColumnCount() throws IOException {
        Path file = tempDir.resolve("bad-columns.csv");
        Files.write(file, List.of(
                "id;label;source;featureCount;status",
                "S-101;cat;camera-1;128",
                "S-102;dog;camera-2;64;READY;extra"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(2, result.getErrors().size());
        assertEquals("columns", result.getErrors().get(0).getField());
        assertEquals("columns", result.getErrors().get(1).getField());
    }

    @Test
    void keepsValidRowsAndCollectsErrorsTogether() throws IOException {
        Path file = tempDir.resolve("mixed.csv");
        Files.write(file, List.of(
                "id;label;source;featureCount;status",
                "S-101;cat;camera-1;128;READY",
                "S-102;dog;camera-2;bad;RAW",
                "S-103;bird;camera-3;64;VALIDATED",
                "S-104;fish;camera-4;32;UNKNOWN"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getSamples().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
        assertEquals("S-103", result.getSamples().get(1).getId());

        assertEquals(2, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals(5, result.getErrors().get(1).getLineNumber());
    }

    @Test
    void throwsDataLoadingExceptionWithCauseWhenFileIsMissing() {
        Path missing = tempDir.resolve("does-not-exist.csv");

        DataLoadingException exception = assertThrows(
                DataLoadingException.class,
                () -> loader.load(missing)
        );

        assertNotNull(exception.getCause());
        assertInstanceOf(IOException.class, exception.getCause());
    }

    @Test
    void recordsErrorForInvalidHeader() throws IOException {
        Path file = tempDir.resolve("bad-header.csv");
        Files.write(file, List.of(
                "wrong;header",
                "S-101;cat;camera-1;128;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(1, result.getErrors().get(0).getLineNumber());
        assertEquals("header", result.getErrors().get(0).getField());
    }
}