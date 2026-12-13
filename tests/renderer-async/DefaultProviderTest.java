import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.world.entity.animal.Pig;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.*;
import settingdust.lazyyyyy.minecraft.util.Event;
import settingdust.lazyyyyy.minecraft.v21_1.lazy_entity_renderers.*;

// Run with the named 1.21.1 client classpath. No game or GL context.
public class DefaultProviderTest {
    static final class Sync implements EntityRendererProvider<Pig>, AsyncRendererProvider {
        public EntityRenderer<Pig> create(Context context) { return new NoopRenderer<>(context); }
        public Function0<EntityRenderer<?>> prepareRenderer(Context context) { return null; }
    }

    public static void main(String[] args) throws Exception {
        var body = PigModel.createBodyLayer(CubeDeformation.NONE);
        var saddle = PigModel.createBodyLayer(new CubeDeformation(0.5f));
        var models = new EntityModelSet() {
            @Override public ModelPart bakeLayer(ModelLayerLocation key) {
                if (key.equals(ModelLayers.PIG)) return body.bakeRoot();
                if (key.equals(ModelLayers.PIG_SADDLE)) return saddle.bakeRoot();
                throw new AssertionError(key);
            }
        };
        var context = new EntityRendererProvider.Context(null, null, null, null, null, models, null);
        var owner = Thread.currentThread();
        var creates = new AtomicInteger();
        var events = new AtomicInteger();
        var event = new Event<Function2<String, EntityRenderer<?>, Unit>>(listeners -> (key, renderer) -> {
            if (Thread.currentThread() != owner) throw new AssertionError("worker published");
            events.incrementAndGet();
            return Unit.INSTANCE;
        });
        var field = AsyncRenderers.class.getDeclaredField("scheduler");
        field.setAccessible(true);
        var scheduler = (RendererTaskScheduler) field.get(null);
        int workers = Math.min(4, Runtime.getRuntime().availableProcessors());
        var started = new CountDownLatch(workers);
        var release = new CountDownLatch(1);
        try {
            for (int i = 0; i < workers; i++) {
                if (!scheduler.trySchedule(() -> {
                    started.countDown();
                    try { release.await(); }
                    catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    return Unit.INSTANCE;
                })) throw new AssertionError("queue rejected worker probe");
            }
            if (!started.await(5, TimeUnit.SECONDS)) throw new AssertionError("workers did not overlap");
        } finally {
            release.countDown();
        }
        System.out.println("PASS concurrent tasks: " + workers + ", CPUs: " + Runtime.getRuntime().availableProcessors());
        for (int i = 0; i < 100; i++) {
            var barrier = new CyclicBarrier(2);
            var done = new CountDownLatch(1);
            EntityRendererProvider<Pig> plain = ctx -> {
                if (Thread.currentThread() == owner || ctx != context) throw new AssertionError();
                creates.incrementAndGet();
                try { barrier.await(5, TimeUnit.SECONDS); }
                catch (Exception e) { throw new AssertionError(e); }
                return new PigRenderer(ctx);
            };
            var providers = Map.of("plain", plain, "sync", new Sync());
            var table = (LazyRendererMap<String, EntityRenderer<?>>) LazyRendererMap.Companion
                .<String, EntityRendererProvider<Pig>, EntityRenderer<?>>createWithAsync("entity", providers,
                    key -> true, event, message -> Unit.INSTANCE, p -> AsyncRenderers.prepare(p, context), p -> p.create(context));
            if (!table.requestForRendering("sync", scheduler) || table.get("sync") == null) throw new AssertionError();
            if (table.requestForRendering("plain", task -> scheduler.trySchedule(() -> {
                try { return task.invoke(); }
                finally { done.countDown(); }
            }))) throw new AssertionError();
            barrier.await(5, TimeUnit.SECONDS);
            new PigRenderer(context);
            if (!done.await(5, TimeUnit.SECONDS) || !table.requestForRendering("plain", scheduler)) throw new AssertionError();
            if (table.get("plain") != table.get("plain")) throw new AssertionError();
        }
        if (creates.get() != 100 || events.get() != 200) throw new AssertionError();
        System.out.println("PASS 100 default worker creates, 100 opt-outs, 200 publications and paired pig bakes");
    }
}