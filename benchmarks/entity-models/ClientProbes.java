package bench.mixin;

import bench.ClientBench;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.Map;

@Mixin(Minecraft.class)
class MenuProbe {
    @Inject(method = "tick", at = @At("TAIL"))
    private void bench$tick(CallbackInfo ci) throws Exception { ClientBench.tick((Minecraft)(Object)this); }
}

@Mixin(EntityRenderers.class)
interface ProviderAccess {
    @org.spongepowered.asm.mixin.gen.Accessor("PROVIDERS")
    static Map<EntityType<?>, EntityRendererProvider<?>> bench$providers() { throw new AssertionError(); }
}

@Mixin(EntityRenderDispatcher.class)
class DispatcherProbe {
    @WrapOperation(method = "onResourceManagerReload", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/entity/EntityRenderers;createEntityRenderers(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)Ljava/util/Map;"))
    private Map<EntityType<?>, EntityRenderer<?>> bench$factory(EntityRendererProvider.Context context,
            Operation<Map<EntityType<?>, EntityRenderer<?>>> original) {
        ClientBench.bakes = ClientBench.layers = 0;
        ClientBench.builds++;
        var flight = Boolean.getBoolean("bench.flight") && ClientBench.factoryNs == 0 ? new jdk.jfr.Recording() : null;
        if (flight != null) {
            flight.enable("jdk.ClassLoad").withStackTrace();
            flight.enable("jdk.ExecutionSample").withPeriod(java.time.Duration.ofMillis(1));
            flight.start();
        }
        ClientBench.measuring = true;
        long t = System.nanoTime();
        var result = ClientBench.build(context, original, ProviderAccess.bench$providers());
        ClientBench.factoryNs = System.nanoTime() - t;
        ClientBench.measuring = false;
        if (flight != null) {
            try (flight) { flight.stop(); flight.dump(java.nio.file.Path.of("factory.jfr")); }
            catch (java.io.IOException ex) { throw new RuntimeException(ex); }
        }
        ClientBench.table = result;
        return result;
    }
}

@Mixin(EntityModelSet.class)
class BakeProbe {
    @com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod(method = "bakeLayer", require = 1)
    private ModelPart bench$bake(ModelLayerLocation key, Operation<ModelPart> original) {
        ModelPart part = original.call(key);
        if (ClientBench.measuring) {
            ClientBench.bakes++;
            if (part.getClass().getName().startsWith("traben.entity_model_features.")) ClientBench.custom++;
        }
        return part;
    }
}

@Mixin(LivingEntityRenderer.class)
class LayerProbe {
    @Inject(method = "addLayer", at = @At("RETURN"))
    private void bench$layer(CallbackInfoReturnable<Boolean> ci) {
        if (ClientBench.measuring && ci.getReturnValueZ()) ClientBench.layers++;
    }
}
