import java.lang.module.*;
import java.util.*;

// Workload adapted from BigLayerBenchmark in JDK-8314986.
public class ResolverBench {
    public static void main(String[] args) {
        int count = Integer.parseInt(args[0]);
        int warmups = Integer.parseInt(args[1]), samples = Integer.parseInt(args[2]);
        Map<String, ModuleReference> modules = new HashMap<>();
        for (int i = 0; i < count; i++) {
            String name = "testmodule" + i;
            modules.put(name, new ModuleReference(ModuleDescriptor.newAutomaticModule(name).build(), null) {
                public ModuleReader open() { throw new UnsupportedOperationException(); }
            });
        }
        Set<ModuleReference> references = new HashSet<>(modules.values());
        ModuleFinder finder = new ModuleFinder() {
            public Optional<ModuleReference> find(String name) { return Optional.ofNullable(modules.get(name)); }
            public Set<ModuleReference> findAll() { return references; }
        };
        Configuration parent = ModuleLayer.boot().configuration();
        ModuleFinder after = ModuleFinder.ofSystem();
        Set<String> roots = modules.keySet();
        for (int i = 0; i <= warmups + samples; i++) {
            long start = System.nanoTime();
            Configuration graph = parent.resolve(finder, after, roots);
            long nanos = System.nanoTime() - start;
            long edges = graph.modules().stream().mapToLong(m -> m.reads().size()).sum();
            if (graph.modules().size() != count) throw new AssertionError("wrong module count");
            String phase = i == 0 ? "first" : i <= warmups ? "warmup" : "warm";
            System.out.println(phase + "," + i + "," + nanos + "," + edges);
        }
    }
}
