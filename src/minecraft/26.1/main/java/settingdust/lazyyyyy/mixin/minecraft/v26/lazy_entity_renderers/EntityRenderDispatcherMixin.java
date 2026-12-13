package settingdust.lazyyyyy.mixin.minecraft.v26.lazy_entity_renderers;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.lazyyyyy.minecraft.v26_1.lazy_entity_renderers.PlayerTable;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererFeatureConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import java.util.Map;

@Mixin(EntityRenderDispatcher.class)
abstract class EntityRenderDispatcherMixin {
    // Only the first call builds playerRenderers. The second builds mannequinRenderers.
    @WrapOperation(
            method = "onResourceManagerReload",
            require = 1,
            at = @At(
                    value = "INVOKE",
                    ordinal = 0,
                    target = "Lnet/minecraft/client/renderer/entity/EntityRenderers;createAvatarRenderers(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)Ljava/util/Map;"))
    private Map<?, ?> lazyyyyy$players(
            EntityRendererProvider.Context context, Operation<Map<?, ?>> original) {
        if (LazyRendererFeatureConfig.INSTANCE.getPlayers()) {
            return PlayerTable.create(() -> original.call(context));
        }
        Map<?, ?> players = original.call(context);
        return PlayerTable.created(players);
    }
}
