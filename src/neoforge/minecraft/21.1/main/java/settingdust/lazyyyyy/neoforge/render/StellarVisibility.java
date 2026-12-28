package settingdust.lazyyyyy.neoforge.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.fml.ModList;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.BooleanSupplier;

public final class StellarVisibility {
    private static final Logger LOG = LogUtils.getLogger();
    private static final SkyClip CLIP = new SkyClip();
    private static final BooleanSupplier SHADERS = shaderCheck();

    private static BooleanSupplier shaderCheck() {
        if (!RenderOptimizations.STELLAR || !ModList.get().isLoaded("iris")) return () -> false;
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object iris = api.getMethod("getInstance").invoke(null);
            var active = MethodHandles.lookup().findVirtual(api, "isShaderPackInUse",
                MethodType.methodType(boolean.class)).bindTo(iris);
            return () -> {
                try { return (boolean) active.invokeExact(); }
                catch (Error fatal) { throw fatal; }
                catch (Throwable unavailable) { return true; }
            };
        } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
            LOG.warn("Cannot inspect Iris, keeping Stellar View rendering", error);
            return () -> true;
        }
    }

    private StellarVisibility() {}

    public static boolean skip(Matrix4f vertex, Vector3f a, Vector3f b, Vector3f c, Vector3f d) {
        if (!RenderOptimizations.STELLAR) return false;
        var shader = RenderSystem.getShader();
        if (shader == null || shader != GameRenderer.getPositionTexShader() || SHADERS.getAsBoolean()) return false;
        return CLIP.outside(vertex, RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), a, b, c, d);
    }
}
