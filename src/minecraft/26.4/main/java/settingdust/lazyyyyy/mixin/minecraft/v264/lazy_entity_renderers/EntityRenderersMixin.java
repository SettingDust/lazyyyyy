package settingdust.lazyyyyy.mixin.minecraft.v264.lazy_entity_renderers;

import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;
import settingdust.lazyyyyy.minecraft.RequiresMinecraft;

import java.util.Map;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import java.util.LinkedHashMap;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererFeatureConfig;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.EntityRendererMapFactory;

@RequiresMinecraft(MinecraftVersion.V26_4)
@Mixin(EntityRenderers.class)
abstract class EntityRenderersMixin {
    @Shadow
    private static ResourceKey<EntityRendererProvider<?>> entityKey(
            Holder.Reference<EntityType<?>> type) {
        throw new AssertionError();
    }

    @WrapMethod(method = "createEntityRenderers", require = 1)
    private static Map<?, ?> lazyyyyy$createRenderers(
            EntityRendererProvider.Context context, Operation<Map<?, ?>> original) {
        if (LazyRendererFeatureConfig.INSTANCE.getEntities()) {
            var providers = new LinkedHashMap<Object, Object>();
            for (var type : BuiltInRegistries.ENTITY_TYPE.holders()) {
                var provider = BuiltInClientRegistries.ENTITY_RENDERER.getValue(entityKey(type));
                if (provider != null) providers.put(type.value(), provider);
            }
            return EntityRendererMapFactory.Companion.create(providers, context);
        }
        Map<?, ?> renderers = original.call(context);
        EntityRendererMapFactory.Companion.notifyCreated(renderers);
        return renderers;
    }
}
