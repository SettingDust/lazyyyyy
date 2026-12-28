package settingdust.lazyyyyy.minecraft.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.GameRenderer;
import settingdust.lazyyyyy.bootstrap.util.LoaderAdapter;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.BooleanSupplier;

public final class StellarVisibility {
    private static final Logger LOG = LogUtils.getLogger();
    private static final SkyClip CLIP = new SkyClip();
    private static BooleanSupplier shaders = shaderCheck();

    private static BooleanSupplier shaderCheck() {
        var loader = LoaderAdapter.getInstance();
        if (!(loader.isModLoaded("iris") || loader.isModLoaded("oculus"))) return () -> false;
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            var lookup = MethodHandles.publicLookup();
            Object iris = lookup.findStatic(api, "getInstance", MethodType.methodType(api)).invoke();
            var active = lookup.findVirtual(api, "isShaderPackInUse",
                MethodType.methodType(boolean.class)).bindTo(iris);
            return () -> {
                try { return (boolean) active.invokeExact(); }
                catch (Throwable error) {
                    shaders = fallback(error);
                    return true;
                }
            };
        } catch (Throwable error) {
            return fallback(error);
        }
    }

    private static BooleanSupplier fallback(Throwable error) {
        if (error instanceof Error fatal && !(fatal instanceof LinkageError)) throw fatal;
        LOG.warn("Cannot inspect the shader pack, keeping Stellar View rendering", error);
        return () -> true;
    }

    private StellarVisibility() {}

    public static boolean skip(Matrix4f vertex, Vector3f a, Vector3f b, Vector3f c, Vector3f d) {
        var shader = RenderSystem.getShader();
        if (shader == null || shader != GameRenderer.getPositionTexShader() || shaders.getAsBoolean()) return false;
        return CLIP.outside(vertex, RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), a, b, c, d);
    }
}
