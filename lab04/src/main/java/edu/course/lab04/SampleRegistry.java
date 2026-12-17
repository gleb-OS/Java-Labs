package edu.course.lab04;

import java.util.HashMap;

public class SampleRegistry {
    private final HashMap<SampleId, DataSample> storage = new HashMap<>();

    public void put(SampleId id, DataSample sample) {
        if (id == null || sample == null) {
            throw new IllegalArgumentException("id and sample must not be null");
        }
        storage.put(id, sample);
    }

    public DataSample get(SampleId id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        return storage.get(id);
    }

    public DataSample remove(SampleId id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        return storage.remove(id);
    }

    public boolean containsKey(SampleId id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        return storage.containsKey(id);
    }

    public int size() {
        return storage.size();
    }
}