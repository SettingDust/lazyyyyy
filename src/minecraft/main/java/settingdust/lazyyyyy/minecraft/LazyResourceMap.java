package settingdust.lazyyyyy.minecraft;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/** A resource generation. Loading one value never locks an unrelated key. */
public final class LazyResourceMap<K, V> extends AbstractMap<K, V> {
    private final Map<K, Slot<V>> slots = new LinkedHashMap<>();

    public LazyResourceMap(Map<K, Supplier<V>> loaders) {
        loaders.forEach((key, loader) -> slots.put(key, new Slot<>(Objects.requireNonNull(loader), null)));
    }

    private static final class Slot<V> {
        private volatile Supplier<V> loader;
        private V value;
        private RuntimeException failure;
        private boolean loading;

        Slot(Supplier<V> loader, V value) {
            this.value = value;
            this.loader = loader;
        }

        V get() {
            if (loader != null) synchronized (this) {
                if (loader != null) {
                    if (loading) throw new IllegalStateException("Recursive resource load");
                    loading = true;
                    try {
                        value = loader.get();
                    } catch (RuntimeException exception) {
                        failure = exception;
                    } finally {
                        loading = false;
                    }
                    loader = null; // Release the resource/loader and publish the result.
                }
            }
            if (failure != null) throw failure;
            return value;
        }
    }

    private static <V> V resolve(Slot<V> slot) { return slot == null ? null : slot.get(); }

    @Override public int size() { return slots.size(); }
    @Override public boolean containsKey(Object key) { return slots.containsKey(key); }
    @Override public V get(Object key) { return resolve(slots.get(key)); }
    @Override public Set<K> keySet() { return slots.keySet(); }
    @Override public void clear() { slots.clear(); }
    @Override public V put(K key, V value) { return resolve(slots.put(key, new Slot<>(null, value))); }
    @Override public V remove(Object key) { return resolve(slots.remove(key)); }

    @Override public Set<Entry<K, V>> entrySet() {
        return new AbstractSet<>() {
            @Override public int size() { return slots.size(); }
            @Override public void clear() { slots.clear(); }
            @Override public Iterator<Entry<K, V>> iterator() {
                var entries = slots.entrySet().iterator();
                return new Iterator<>() {
                    @Override public boolean hasNext() { return entries.hasNext(); }
                    @Override public void remove() { entries.remove(); }
                    @Override public Entry<K, V> next() {
                        var entry = entries.next();
                        return new Entry<>() {
                            @Override public K getKey() { return entry.getKey(); }
                            @Override public V getValue() { return entry.getValue().get(); }
                            @Override public V setValue(V v) { return entry.setValue(new Slot<>(null, v)).get(); }
                            @Override public boolean equals(Object other) {
                                return other instanceof Entry<?, ?> e && Objects.equals(getKey(), e.getKey())
                                        && Objects.equals(getValue(), e.getValue());
                            }
                            @Override public int hashCode() { return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue()); }
                        };
                    }
                };
            }
        };
    }
}
