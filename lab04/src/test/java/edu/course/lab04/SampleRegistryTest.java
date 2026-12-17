package edu.course.lab04;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;

class SampleRegistryTest {

    static final class CollidingKey {
        private final String name;

        CollidingKey(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            CollidingKey that = (CollidingKey) o;
            return Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    static class MutableKey {
        private String code;

        MutableKey(String code) {
            this.code = code;
        }

        void setCode(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            MutableKey that = (MutableKey) o;
            return Objects.equals(code, that.code);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code);
        }
    }

    @Test
    void twoEqualSampleIdInstancesFindSameValue() {
        SampleRegistry registry = new SampleRegistry();
        SampleId key1 = new SampleId("mnist", 1);
        SampleId key2 = new SampleId("mnist", 1);
        DataSample sample = new DataSample("digit-7", new double[]{0.1, 0.9});

        registry.put(key1, sample);

        assertNotSame(key1, key2);
        assertTrue(registry.containsKey(key2));
        assertSame(sample, registry.get(key2));
    }

    @Test
    void puttingWithEqualKeyReplacesValueWithoutIncreasingSize() {
        SampleRegistry registry = new SampleRegistry();
        SampleId key1 = new SampleId("mnist", 1);
        SampleId key2 = new SampleId("mnist", 1);
        DataSample first = new DataSample("old", new double[]{1.0});
        DataSample second = new DataSample("new", new double[]{2.0});

        registry.put(key1, first);
        registry.put(key2, second);

        assertEquals(1, registry.size());
        assertSame(second, registry.get(key1));
    }

    @Test
    void supportsContainsAndRemove() {
        SampleRegistry registry = new SampleRegistry();
        SampleId key = new SampleId("cifar", 10);
        DataSample sample = new DataSample("cat", new double[]{0.5});

        registry.put(key, sample);
        assertTrue(registry.containsKey(key));
        assertSame(sample, registry.remove(key));
        assertFalse(registry.containsKey(key));
        assertNull(registry.get(key));
        assertEquals(0, registry.size());
    }

    @Test
    void unequalKeysWithSameHashCodeStoreDifferentValues() {
        Map<CollidingKey, String> map = new HashMap<>();
        CollidingKey first = new CollidingKey("alpha");
        CollidingKey second = new CollidingKey("beta");

        map.put(first, "value-1");
        map.put(second, "value-2");

        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, second);
        assertEquals(2, map.size());
        assertEquals("value-1", map.get(first));
        assertEquals("value-2", map.get(second));
    }

    @Test
    void equalsWithNullAndOtherTypeReturnsFalse() {
        SampleId id = new SampleId("mnist", 1);

        assertFalse(id.equals(null));
        assertFalse(id.equals("mnist#1"));
    }

    @Test
    void mutatingKeyAfterPutBreaksHashMapLookup() {
        Map<MutableKey, String> map = new HashMap<>();
        MutableKey key = new MutableKey("v1");
        map.put(key, "stored");

        assertTrue(map.containsKey(key));

        key.setCode("v2");

        assertEquals(1, map.size());
        assertFalse(map.containsKey(key));
        assertNull(map.get(key));
        assertNull(map.get(new MutableKey("v1")));
    }
}