package settingdust.lazyyyyy.faster_mixin.resource_provider;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import org.spongepowered.asm.launch.platform.container.IContainerHandle;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigSource;
import org.spongepowered.asm.mixin.refmap.ReferenceMapper;
import org.spongepowered.asm.service.*;

public final class RefmapBench {
    static final int KEYS = 64;
    static final String[] CASES = {"same", "other", "absent"};
    static class Source implements IResourceProvider, IMixinConfigSource {
        final Path root;
        long calls;
        Source(Path root) { this.root = root; }
        public String getId() { return "owner"; }
        public String getDescription() { return root.toString(); }
        public InputStream lazyyyyy$getResourceAsStream(String name) throws IOException {
            calls++;
            return Files.newInputStream(root.resolve(name));
        }
    }

    // A real resource classpath, without launching Fabric, Forge or a game.
    static final class Service extends MixinServiceAbstract {
        final URLClassLoader loader;
        long calls;
        Service(URLClassLoader loader) { this.loader = loader; }
        public InputStream getResourceAsStream(String name) { calls++; return loader.getResourceAsStream(name); }
        public String getName() { return "bench"; }
        public boolean isValid() { return true; }
        public Collection<String> getPlatformAgents() { return List.of(); }
        public IContainerHandle getPrimaryContainer() { throw new UnsupportedOperationException(); }
        public IClassProvider getClassProvider() { throw new UnsupportedOperationException(); }
        public IClassBytecodeProvider getBytecodeProvider() { throw new UnsupportedOperationException(); }
        public ITransformerProvider getTransformerProvider() { throw new UnsupportedOperationException(); }
        public IClassTracker getClassTracker() { throw new UnsupportedOperationException(); }
        public IMixinAuditTrail getAuditTrail() { throw new UnsupportedOperationException(); }
    }

    static void install(Service service) throws ReflectiveOperationException {
        MixinService.boot();
        var instance = MixinService.class.getDeclaredField("instance");
        var field = MixinService.class.getDeclaredField("service");
        instance.setAccessible(true);
        field.setAccessible(true);
        field.set(instance.get(null), service);
        if (MixinService.getService() != service) throw new AssertionError("Service not installed");
    }

    // Separate from timing: Fabric-style null, broken I/O, and a source without a provider.
    static void verifyCompatibility(Service service) {
        var unknown = new IMixinConfigSource() {
            public String getId() { return "unknown"; }
            public String getDescription() { return getId(); }
        };
        for (boolean fallback : new boolean[] {false, true}) {
            for (int kind = 0; kind < 3; kind++) {
                boolean broken = kind == 2;
                var provider = new Source(null) {
                    public InputStream lazyyyyy$getResourceAsStream(String name) throws IOException {
                        calls++;
                        if (broken) throw new IOException("fixture I/O failure");
                        return null;
                    }
                };
                long before = service.calls;
                var mapper = ReferenceMapperCreator.read("other0.json", kind == 0 ? unknown : provider, fallback);
                boolean hit = kind != 1 || fallback;
                if (provider.calls != (kind == 0 ? 0 : 1) || service.calls - before != (hit ? 1 : 0)
                        || (hit ? mapper.isDefault() || !"other0".equals(mapper.remap("bench/Mixin", "key"))
                                : mapper != ReferenceMapper.DEFAULT_MAPPER))
                    throw new AssertionError("Compatibility path " + kind + "/" + fallback);
            }
        }
    }

    static void verifySearchPolicy(Service service, Source owner) {
        String listed = "compat/example.mixins.json";
        var selective = new ReferenceMapperCreator.SearchPolicy(false, Set.of(listed));
        var global = new ReferenceMapperCreator.SearchPolicy(true, Set.of());
        for (String config : List.of(listed, "example.mixins.json", "compat/Example.mixins.json", "other0.json")) {
            for (var policy : List.of(selective, global)) {
                long before = service.calls;
                var mapper = ReferenceMapperCreator.read("other0.json", owner, policy.allowsGlobalSearch(config));
                boolean expected = policy == global || listed.equals(config);
                if (service.calls - before != (expected ? 1 : 0) || mapper.isDefault() == expected
                        || (expected && !"other0".equals(mapper.remap("bench/Mixin", "key")))) {
                    throw new AssertionError("Unexpected refmap fallback for " + config + " with " + policy);
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Path dir = Path.of(args[0]);
        int jars = Integer.parseInt(args[1]), warm = Integer.parseInt(args[3]), samples = Integer.parseInt(args[4]);
        String mode = args[2];
        int fork = Integer.parseInt(args[5]);
        boolean stock = mode.equals("stock"), fallback = mode.equals("on");
        URL[] urls = new URL[jars];
        for (int j = 0; j < jars; j++) urls[j] = dir.resolve(j + ".jar").toUri().toURL();
        String[][] names = new String[3][KEYS];
        for (int c = 0; c < 3; c++) for (int k = 0; k < KEYS; k++) names[c][k] = CASES[c] + k + ".json";
        try (var loader = new URLClassLoader(urls, null);
             var fs = FileSystems.newFileSystem(dir.resolve(jars / 2 + ".jar"))) {
            var service = new Service(loader);
            install(service);
            var owner = new Source(fs.getPath("/"));
            verifyCompatibility(service);
            verifySearchPolicy(service, owner);
            for (int round = 0; round < warm + samples; round++) {
                for (int n = 0; n < 3; n++) {
                    int c = (n + round + fork) % 3;
                    boolean hit = c == 0 || c == 1 && (stock || fallback);
                    long local0 = owner.calls, global0 = service.calls;
                    ReferenceMapper[] results = new ReferenceMapper[KEYS];
                    long start = System.nanoTime();
                    for (int k = 0; k < KEYS; k++) {
                        String name = names[c][k];
                        results[k] = stock ? ReferenceMapper.read(name) : ReferenceMapperCreator.read(name, owner, fallback);
                    }
                    long ns = System.nanoTime() - start;
                    long local = owner.calls - local0, global = service.calls - global0;
                    if (local != (stock ? 0 : KEYS) || global != (stock || fallback && c != 0 ? KEYS : 0))
                        throw new AssertionError("Unexpected lookup counts: " + local + "/" + global);
                    for (int k = 0; k < KEYS; k++) {
                        var mapper = results[k];
                        if (hit ? (mapper.isDefault() || !names[c][k].equals(mapper.getResourceName())
                                || !(CASES[c] + k).equals(mapper.remap("bench/Mixin", "key")))
                                : mapper != ReferenceMapper.DEFAULT_MAPPER)
                            throw new AssertionError(mode + "/" + names[c][k] + ": " + mapper.getStatus());
                    }
                    System.out.printf("%s,%d,%s,%d,%d,%d,%d,%d%n", round < warm ? "warmup" : "sample",
                        round < warm ? round + 1 : round - warm + 1, CASES[c], KEYS, ns, local, global, hit ? KEYS : 0);
                }
            }
        }
    }
}
