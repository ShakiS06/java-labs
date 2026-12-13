package edu.course.lab04;

import java.util.HashMap;

public final class SampleRegistry {
    private final HashMap<SampleId, DataSample> samples = new HashMap<>();

    /** Возвращает предыдущее наблюдение или null при первом добавлении. */
    public DataSample put(SampleId id, DataSample sample) {
        checkId(id);
        if (sample == null) {
            throw new IllegalArgumentException("Укажите наблюдение");
        }
        return samples.put(id, sample);
    }

    public DataSample get(SampleId id) {
        checkId(id);
        return samples.get(id);
    }

    public DataSample remove(SampleId id) {
        checkId(id);
        return samples.remove(id);
    }

    public boolean containsKey(SampleId id) {
        checkId(id);
        return samples.containsKey(id);
    }

    public int size() {
        return samples.size();
    }

    private static void checkId(SampleId id) {
        if (id == null) {
            throw new IllegalArgumentException("Укажите ключ наблюдения");
        }
    }
}
