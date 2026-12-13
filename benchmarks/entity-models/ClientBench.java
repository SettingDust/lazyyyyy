package bench;

import kotlin.Unit;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.EntityType;

public final class ClientBench {
    public static Map<EntityType<?>, EntityRenderer<?>> table;
    private static final boolean LAZY = Boolean.getBoolean("bench.lazy");
    private static final RendererEvents<EntityRenderer<?>, Object, Object, Object> EVENTS = new RendererEvents<>();
    private static final Set<EntityType<?>> asyncDone = ConcurrentHashMap.newKeySet();
    private static final Set<EntityType<?>> asyncFailed = ConcurrentHashMap.newKeySet();
    private static final List<String> asyncRows = Collections.synchronizedList(new ArrayList<>());
    private static long asyncStart;

    private static final class TimedProvider<T extends net.minecraft.world.entity.Entity> implements EntityRendererProvider<T> {
        private final EntityType<?> key;
        private final EntityRendererProvider<T> delegate;
        TimedProvider(EntityType<?> key, EntityRendererProvider<T> delegate) { this.key = key; this.delegate = delegate; }
        public EntityRenderer<T> create(Context context) {
            long begin = System.nanoTime();
            String thread = Thread.currentThread().getName().replace(",", ";");
            try {
                EntityRenderer<T> renderer = delegate.create(context);
                asyncRows.add(key + "," + (System.nanoTime() - begin) + "," + thread + ",success,");
                return renderer;
            } catch (RuntimeException | Error failure) {
                String detail = failure.getClass().getName() + ":" + String.valueOf(failure.getMessage()).replace(",", ";").replace("\n", " ");
                asyncRows.add(key + "," + (System.nanoTime() - begin) + "," + thread + ",failure," + detail);
                throw failure;
            }
        }
    }
    private static final class Fixture<T extends net.minecraft.world.entity.Entity>
            implements EntityRendererProvider<T>, settingdust.lazyyyyy.minecraft.v21_1.lazy_entity_renderers.AsyncRendererProvider {
        private final EntityRendererProvider<T> original;
        Fixture(EntityRendererProvider<T> original) { this.original = original; }
        public EntityRenderer<T> create(Context context) { return original.create(context); }
        public kotlin.jvm.functions.Function0<EntityRenderer<?>> prepareRenderer(Context context) {
            var models = new net.minecraft.client.model.geom.EntityModelSet();
            var roots = ((settingdust.lazyyyyy.mixin.minecraft.v21.lazy_entity_renderers.async.ModelSetAccessor) context.getModelSet()).lazyyyyy$roots();
            ((settingdust.lazyyyyy.mixin.minecraft.v21.lazy_entity_renderers.async.ModelSetAccessor) models).lazyyyyy$roots(Map.copyOf(roots));
            var snapshot = new Context(context.getEntityRenderDispatcher(), context.getItemRenderer(),
                context.getBlockRenderDispatcher(), context.getItemInHandRenderer(), context.getResourceManager(), models, context.getFont());
            var owner = Thread.currentThread();
            return () -> {
                if (Thread.currentThread() == owner) throw new AssertionError("Inline creation");
                constructorThread = Thread.currentThread();
                return create(snapshot);
            };
        }
    }
    public static Map<EntityType<?>, EntityRenderer<?>> build(EntityRendererProvider.Context context,
            Operation<Map<EntityType<?>, EntityRenderer<?>>> original, Map<EntityType<?>, EntityRendererProvider<?>> providers) {
        var event = EVENTS.getENTITY_RENDERER_CREATED();
        if (Boolean.getBoolean("bench.async")) {
            var fixtures = new LinkedHashMap<>(providers);
            fixtures.replaceAll((key, provider) -> new TimedProvider(key, (EntityRendererProvider) provider));
            EVENTS.getENTITY_RENDERER_CREATED();
            asyncStart = 0;
            asyncDone.clear();
            asyncFailed.clear();
            asyncRows.clear();
            return LazyRendererMap.Companion.createWithAsync("entity", fixtures, key -> true, event,
                message -> Unit.INSTANCE,
                provider -> settingdust.lazyyyyy.minecraft.v21_1.lazy_entity_renderers.AsyncRenderers.prepare(provider, context),
                provider -> provider.create(context));
        }
        if (DETAIL && LAZY) {
            Map<EntityType<?>, EntityRendererProvider<?>> traced = new LinkedHashMap<>();
            providers.forEach((key, provider) -> traced.put(key, ctx -> {
                long t = System.nanoTime();
                var renderer = provider.create(ctx);
                long ns = System.nanoTime() - t;
                timings.add(round + "," + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(key) + "," + ns);
                return (EntityRenderer)renderer;
            }));
            providers = traced;
        }
        if (LAZY) return LazyRendererMap.Companion.create("entity", providers, key -> true, event,
            message -> { System.out.println(message); return Unit.INSTANCE; }, provider -> provider.create(context));
        var result = original.call(context);
        var notify = event.getInvoker();
        result.forEach(notify::invoke);
        return result;
    }
    public static int bakes, layers, builds;
    public static boolean measuring;
    public static int custom;
    static Thread constructorThread;
    static int publishes, skipped;
    static final boolean DETAIL = Boolean.getBoolean("bench.detail");
    static final List<String> timings = new ArrayList<>();
    public static long factoryNs;
    private static int round;
    private static CompletableFuture<Void> reload;
    private static long start;
    private static final Path CSV = Path.of("measure.csv");
    private static final List<EntityType<?>> SAMPLE = List.of(EntityType.COW, EntityType.ZOMBIE,
        EntityType.SKELETON, EntityType.CREEPER, EntityType.SHEEP, EntityType.PIG, EntityType.CHICKEN, EntityType.SPIDER);

    public static void tick(Minecraft mc) throws Exception {
        if (round >= 6 || !(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
        if (reload != null) {
            if (!reload.isDone()) return;
            reload.join();
        }
        if (Boolean.getBoolean("bench.async")) {
            var actual = ((settingdust.lazyyyyy.mixin.minecraft.v21.lazy_entity_renderers.async.DispatcherAccessor)
                mc.getEntityRenderDispatcher()).lazyyyyy$renderers();
            if (actual != table) throw new AssertionError("Wrong renderer table");
            if (asyncStart == 0) asyncStart = System.nanoTime();
            for (var key : actual.keySet()) {
                if (asyncDone.contains(key) || asyncFailed.contains(key)) continue;
                try {
                    if (settingdust.lazyyyyy.minecraft.v21_1.lazy_entity_renderers.AsyncRenderers.ready(actual, key)) {
                        Objects.requireNonNull(actual.get(key));
                        asyncDone.add(key);
                    }
                } catch (Throwable failure) {
                    asyncFailed.add(key);
                    String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(key).toString();
                    if (asyncRows.stream().noneMatch(row -> row.startsWith(id + ",") && row.contains(",failure,")))
                        asyncRows.add(id + ",0," + Thread.currentThread().getName() + ",failure," + failure.getClass().getName() + ":" + String.valueOf(failure.getMessage()).replace(",", ";"));
                }
            }
            if (asyncDone.size() + asyncFailed.size() < actual.size()) return;
            List<String> output = new ArrayList<>();
            output.add("entity,construction_ns,thread,status,error");
            output.addAll(asyncRows);
            Files.write(Path.of("async-renderers.csv"), output);
            long elapsed = System.nanoTime() - asyncStart;
            String summary = "profile=" + System.getProperty("bench.profile") + "\nentries=" + actual.size() + "\nsucceeded=" + asyncDone.size() + "\nfailed=" + asyncFailed.size() + "\nwall_ns=" + elapsed + "\nworker_threads=" + asyncRows.stream().map(row -> row.split(",", -1)[2]).distinct().toList();
            Files.writeString(Path.of("async-summary.txt"), summary);
            System.out.println("[AsyncRendererStress] " + summary.replace("\n", " "));
            mc.stop();
            return;
        }
        long wall = round == 0 ? 0 : System.nanoTime() - start;
        String mode = Files.readString(Path.of("mode.txt"));
        String profile = System.getProperty("bench.profile");
        var loader = net.fabricmc.loader.api.FabricLoader.getInstance();
        boolean mods = !profile.equals("base");
        boolean fresh = mc.getResourceManager().getResource(net.minecraft.resources.ResourceLocation.withDefaultNamespace("optifine/cem/cow.jem"))
                .map(r -> r.sourcePackId().equals("file/fresh.zip")).orElse(false);
        if (fresh != profile.equals("fresh") || loader.isModLoaded("entity_model_features") != mods
                || loader.isModLoaded("entity_texture_features") != mods)
            throw new IllegalStateException("Wrong benchmark profile: " + profile);
        if (round == 0) Files.writeString(CSV, "mode,round,entries,reload_ns,factory_ns,initial_bakes,initial_layers,sparse_ns,sparse_bakes,sparse_layers,rest_ns,rest_bakes,rest_layers,map\n");
        if (builds != 1 || table == null || table.size() < 100 || mode.equals("lazy") !=
                table.getClass().getName().equals("settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererMap"))
            throw new IllegalStateException("Wrong factory: " + mode + " " + builds + " " + (table == null ? null : table.getClass()));
        int b0 = bakes, l0 = layers;
        measuring = true;
        long t = System.nanoTime();
        for (var key : SAMPLE) Objects.requireNonNull(table.get(key));
        long partial = System.nanoTime() - t;
        int b1 = bakes, l1 = layers;
        t = System.nanoTime();
        for (var value : table.values()) Objects.requireNonNull(value);
        long rest = System.nanoTime() - t;
        measuring = false;
        if (LAZY ? (b0 != 0 || l0 != 0 || b1 == 0 || l1 == 0 || bakes <= b1 || layers <= l1)
                 : (bakes != b0 || layers != l0)) throw new IllegalStateException("Unexpected creation phase");
        if (bakes == 0 || layers == 0) throw new IllegalStateException("Missing model or layer probes");
        String row = String.format(Locale.ROOT, "%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%s%n",
            mode, round, table.size(), wall, factoryNs, b0, l0, partial, b1-b0, l1-l0, rest, bakes-b1, layers-l1, table.getClass().getName());
        Files.writeString(CSV, row, StandardOpenOption.APPEND);
        System.out.println("[RendererModels] " + profile + " round=" + round + " EMF roots=" + custom);
        if (DETAIL && LAZY) {
            if (timings.size() != table.size()) throw new AssertionError(timings.size());
            Files.write(Path.of("providers.csv"), timings, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            timings.clear();
        }
        custom = 0;
        System.out.print("[RendererBench] " + row);
        table = null;
        builds = 0;
        if (++round == 6) mc.stop();
        else {
            start = System.nanoTime();
            reload = mc.reloadResourcePacks();
        }
    }
}
