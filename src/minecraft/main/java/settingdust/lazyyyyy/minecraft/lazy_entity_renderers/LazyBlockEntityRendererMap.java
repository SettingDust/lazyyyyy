package settingdust.lazyyyyy.minecraft.lazy_entity_renderers;

import java.util.AbstractMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@SuppressWarnings({"rawtypes", "unchecked"})
public final class LazyBlockEntityRendererMap extends AbstractMap {
    private final LinkedHashMap cache;

    public LazyBlockEntityRendererMap(final Map initial) {
        cache = new LinkedHashMap(initial);
    }

    @Override
    public Set<Entry> entrySet() {
        return cache.entrySet();
    }

    @Override
    public Object put(final Object key, final Object value) {
        return cache.put(key, value);
    }

    @Override
    public Object get(final Object key) {
        final Object current = cache.get(key);
        if (current instanceof LazyResolvedRenderer renderer) {
            final Object resolved = renderer.resolveNow();
            cache.put(key, resolved);
            return resolved;
        }
        return current;
    }
}