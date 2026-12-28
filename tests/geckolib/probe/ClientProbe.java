package probe;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.loading.object.BakedAnimations;

@Mod("geckoprobe")
public class ClientProbe {
    public static final ResourceLocation FIXTURE = new ResourceLocation("geckoprobe", "animations/probe.animation.json");
    public static final AtomicInteger loads = new AtomicInteger();
    private CompletableFuture<Void> reload;
    private BakedAnimations previous;
    private boolean finished;

    public ClientProbe() { MinecraftForge.EVENT_BUS.addListener(this::tick); }

    private void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        if (finished || event.phase != TickEvent.Phase.END || mc.f_91080_ == null || mc.m_91265_() != null) return;
        try {
            if (reload != null) {
                if (!reload.isDone()) return;
                reload.join();
            }
            var cache = GeckoLibCache.getBakedAnimations();
            int generation = reload == null ? 0 : 1;
            if (!cache.containsKey(FIXTURE)) throw new AssertionError("fixture missing");
            int before = loads.get();
            int expected = generation + (Boolean.getBoolean("probe.eager") ? 1 : 0);
            if (before != expected) throw new AssertionError("before get: expected " + expected + ", got " + before);
            var value = cache.get(FIXTURE);
            if (value == null || value.getAnimation("animation.geckoprobe.bake_counter") == null || value == previous || cache.get(FIXTURE) != value || loads.get() != generation + 1)
                throw new AssertionError("wrong value, stale generation or unexpected load count: " + loads);
            System.out.println("GECKOPROBE generation=" + generation + " before=" + before + " after=" + loads);
            if (previous == null) {
                previous = value;
                reload = mc.m_91391_();
            } else finish("PASS");
        } catch (Throwable error) {
            error.printStackTrace();
            finish("FAIL: " + error);
        }
    }

    private void finish(String result) {
        finished = true;
        try { Files.writeString(Path.of("probe.result"), result); }
        catch (Exception error) { throw new RuntimeException(error); }
    }
}
