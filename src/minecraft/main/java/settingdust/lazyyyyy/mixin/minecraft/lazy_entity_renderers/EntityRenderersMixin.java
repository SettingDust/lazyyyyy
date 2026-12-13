package settingdust.lazyyyyy.mixin.minecraft.lazy_entity_renderers;

import java.util.Map;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererFeatureConfig;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.EntityRendererMapFactory;

@Mixin(EntityRenderers.class)
abstract class EntityRenderersMixin {
    @Shadow @Final private static Map<?, ?> PROVIDERS;

    @WrapMethod(method = "createEntityRenderers", require = 1)
    private static Map<?, ?> lazyyyyy$createRenderers(
            EntityRendererProvider.Context context, Operation<Map<?, ?>> original) {
        if (LazyRendererFeatureConfig.INSTANCE.getEntities()) {
            return EntityRendererMapFactory.Companion.create(PROVIDERS, context);
        }
        Map<?, ?> renderers = original.call(context);
        EntityRendererMapFactory.Companion.notifyCreated(renderers);
        return renderers;
    }
}
