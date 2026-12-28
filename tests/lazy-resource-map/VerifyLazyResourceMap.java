import settingdust.lazyyyyy.minecraft.LazyResourceMap;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class VerifyLazyResourceMap {
    public static void main(String[] args) throws Exception {
        var calls = new AtomicInteger();
        var ready = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var map = new LazyResourceMap<String, Integer>(Map.of("idle", () -> { throw new AssertionError(); },
                "used", () -> {
                    calls.incrementAndGet();
                    ready.countDown();
                    try { if (!release.await(10, TimeUnit.SECONDS)) throw new AssertionError("timeout"); }
                    catch (InterruptedException e) { throw new AssertionError(e); }
                    return 42;
                }, "other", () -> 17));
        assert map.size() == 3 && !map.isEmpty() && map.get("unknown") == null;
        assert map.values().size() == 3 && !map.values().isEmpty();
        assert map.keySet().equals(Set.of("idle", "used", "other"));
        assert map.entrySet().stream().map(Map.Entry::getKey).count() == 3;
        for (var entry : map.entrySet()) assert map.containsKey(entry.getKey());
        assert calls.get() == 0;
        var threads = Executors.newFixedThreadPool(8);
        try {
            var reads = new ArrayList<Future<Integer>>();
            for (int i = 0; i < 6; i++) reads.add(threads.submit(() -> map.get("used")));
            assert ready.await(5, TimeUnit.SECONDS);
            assert threads.submit(() -> map.get("other")).get(5, TimeUnit.SECONDS) == 17;
            release.countDown();
            for (var read : reads) assert read.get(5, TimeUnit.SECONDS) == 42;
            assert calls.get() == 1;
        } finally { release.countDown(); threads.shutdownNow(); }
        assert map.keySet().remove("idle");
        assert map.put("used", 2) == 42 && map.get("used") == 2;
        assert map.remove("used") == 2 && !map.containsKey("used");
        map.clear();
        assert map.isEmpty();
        var invalid = new LazyResourceMap<String, Integer>(Map.of("invalid", () -> null));
        assert invalid.containsKey("invalid") && invalid.get("invalid") == null && invalid.isEmpty();
        var mixed = new LazyResourceMap<String, Integer>(Map.of(
                "missing", () -> null, "one", () -> 1, "two", () -> 2));
        assert !mixed.containsValue(null);
        assert mixed.values().stream().sorted().toList().equals(java.util.List.of(1, 2));
        assert !mixed.containsKey("missing");
        var it = mixed.values().iterator();
        int removed = it.next();
        assert it.hasNext() && it.hasNext();
        it.remove();
        assert !mixed.containsValue(removed) && mixed.containsValue(it.next());
        assert !it.hasNext();
        var missing = new LazyResourceMap<String, Integer>(Map.of("missing", () -> null));
        assert !missing.values().isEmpty() && missing.values().size() == 1;
        assert missing.values().stream().count() == 0 && missing.isEmpty();
        var visited = new java.util.HashMap<String, Integer>();
        var resources = new LazyResourceMap<String, Integer>(Map.of("missing", () -> null, "ok", () -> 4));
        resources.forEach(visited::put);
        assert visited.equals(Map.of("ok", 4)) && resources.size() == 1;
        var error = new IllegalArgumentException("bad animation");
        var errors = new AtomicInteger();
        var bad = new LazyResourceMap<>(Map.of("bad", () -> { errors.incrementAndGet(); throw error; }));
        for (int i = 0; i < 2; i++) {
            try { bad.get("bad"); throw new AssertionError("missing exception"); }
            catch (IllegalArgumentException actual) { assert actual == error; }
        }
        try { bad.values().iterator().hasNext(); throw new AssertionError("missing exception"); }
        catch (IllegalArgumentException actual) { assert actual == error; }
        try { bad.forEach((key, value) -> { throw new AssertionError(); }); throw new AssertionError("missing exception"); }
        catch (IllegalArgumentException actual) { assert actual == error; }
        assert bad.containsKey("bad");
        assert errors.get() == 1;
        System.out.println("PASS lazy enumeration, concurrent reads, mutation and memoization");
    }
}
