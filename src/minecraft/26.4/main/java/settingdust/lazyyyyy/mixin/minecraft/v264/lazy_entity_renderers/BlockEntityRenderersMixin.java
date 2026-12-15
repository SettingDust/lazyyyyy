package settingdust.lazyyyyy.mixin.minecraft.v264.lazy_entity_renderers;

import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;
import settingdust.lazyyyyy.minecraft.RequiresMinecraft;

import java.util.Map;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import java.util.LinkedHashMap;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererFeatureConfig;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.BlockEntityRendererMapFactory;

@RequiresMinecraft(MinecraftVersion.V26_4)
@Mixin(BlockEntityRenderers.class)
abstract class BlockEntityRenderersMixin {
    @Shadow
    private static ResourceKey<BlockEntityRendererProvider<?, ?>> blockEntityKey(
            BlockEntityType<?> type) {
        throw new AssertionError();
    }

    @WrapMethod(method = "createEntityRenderers", require = 1)
    private static Map<?, ?> lazyyyyy$createRenderers(
            BlockEntityRendererProvider.Context context, Operation<Map<?, ?>> original) {
        if (LazyRendererFeatureConfig.INSTANCE.getBlockEntities()) {
            var providers = new LinkedHashMap<Object, Object>();
            for (var type : BuiltInRegistries.BLOCK_ENTITY_TYPE) {
                var provider = BuiltInClientRegistries.BLOCK_ENTITY_RENDERER.getValue(blockEntityKey(type));
                if (provider != null) providers.put(type, provider);
            }
            return BlockEntityRendererMapFactory.Companion.create(providers, context);
        }
        Map<?, ?> renderers = original.call(context);
        BlockEntityRendererMapFactory.Companion.notifyCreated(renderers);
        return renderers;
    }
}
