package settingdust.lazyyyyy.minecraft;

import java.util.AbstractCollection;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/** A resource generation. Loading one value never locks an unrelated key. */
public final class LazyResourceMap<K, V> extends AbstractMap<K, V> {
    private final Map<K, Slot<V>> slots = new ConcurrentHashMap<>();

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

    private V resolve(Object key, Slot<V> slot) {
        if (slot == null) return null;
        V value = slot.get();
        if (value == null) slots.remove(key, slot);
        return value;
    }

    @Override public int size() { return slots.size(); }
    @Override public boolean containsKey(Object key) { return key != null && slots.containsKey(key); }
    @Override public V get(Object key) { return key == null ? null : resolve(key, slots.get(key)); }
    @Override public Set<K> keySet() { return slots.keySet(); }
    @Override public void clear() { slots.clear(); }
    @Override public V put(K key, V value) { return resolve(key, slots.put(key, new Slot<>(null, Objects.requireNonNull(value)))); }
    @Override public V remove(Object key) { return key == null ? null : resolve(key, slots.remove(key)); }

    @Override public void forEach(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action);
        slots.forEach((key, slot) -> {
            V value = resolve(key, slot);
            if (value != null) action.accept(key, value);
        });
    }

    @Override public boolean containsValue(Object value) {
        return value != null && values().contains(value);
    }

    @Override public Collection<V> values() {
        return new AbstractCollection<>() {
            @Override public void clear() { slots.clear(); }
            // Metadata counts unresolved keys. Traversal drops null results and propagates cached exceptions.
            @Override public int size() { return slots.size(); }
            @Override public Spliterator<V> spliterator() {
                return Spliterators.spliteratorUnknownSize(iterator(), Spliterator.NONNULL);
            }
            @Override public Iterator<V> iterator() {
                var entries = slots.entrySet().iterator();
                return new Iterator<>() {
                    private Entry<K, Slot<V>> pending, last;

                    @Override public boolean hasNext() {
                        while (pending == null && entries.hasNext()) {
                            var entry = entries.next();
                            if (resolve(entry.getKey(), entry.getValue()) != null) pending = entry;
                        }
                        return pending != null;
                    }
                    @Override public V next() {
                        if (!hasNext()) throw new NoSuchElementException();
                        last = pending;
                        pending = null;
                        return last.getValue().value;
                    }
                    @Override public void remove() {
                        // hasNext may already have advanced the backing iterator.
                        if (last == null) throw new IllegalStateException();
                        slots.remove(last.getKey(), last.getValue());
                        last = null;
                    }
                };
            }
        };
    }

    // Key-only traversal must never resolve slots. A first getValue() can discover a missing resource.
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
                            @Override public V getValue() { return resolve(entry.getKey(), entry.getValue()); }
                            @Override public V setValue(V v) { return resolve(entry.getKey(), entry.setValue(new Slot<>(null, Objects.requireNonNull(v)))); }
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
