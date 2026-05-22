package settingdust.lazyyyyy.mixin.minecraft.v21.lazy_entity_renderers;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.OnDemandEntityRenderer;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.OnDemandPlayerRenderer;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererCompatPolicy;

@Mixin(EntityRenderers.class)
public class EntityRenderersMixin {
    @WrapOperation(
            method = "lambda$createEntityRenderers$26",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    remap = true,
                    target = "Lnet/minecraft/client/renderer/entity/EntityRendererProvider;create(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)Lnet/minecraft/client/renderer/entity/EntityRenderer;"
            )
    )
    private static <T extends Entity> EntityRenderer<T> lazyyyyy$wrapEntityRenderer(
            final EntityRendererProvider<T> instance,
            final EntityRendererProvider.Context context,
            final Operation<EntityRenderer<T>> original,
            @Local(argsOnly = true) final EntityType<T> type
    ) {
        if (!RendererCompatPolicy.INSTANCE.shouldUseLazyForEntityType(type)) {
            return original.call(instance, context);
        }
        return new OnDemandEntityRenderer<>(context, () -> original.call(instance, context));
    }

    @SuppressWarnings("unchecked")
    @WrapOperation(
            method = "lambda$createPlayerRenderers$27",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    remap = true,
                    target = "Lnet/minecraft/client/renderer/entity/EntityRendererProvider;create(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)Lnet/minecraft/client/renderer/entity/EntityRenderer;"
            )
    )
    private static <T extends Player> EntityRenderer<T> lazyyyyy$wrapPlayerRenderer(
            final EntityRendererProvider<T> instance,
            final EntityRendererProvider.Context context,
            final Operation<EntityRenderer<T>> original,
            @Local(argsOnly = true) final PlayerSkin.Model skinModel
    ) {
        if (!RendererCompatPolicy.INSTANCE.shouldUseLazyForPlayer()) {
            return original.call(instance, context);
        }
        final boolean useSlimModel = skinModel == PlayerSkin.Model.SLIM;
        return (EntityRenderer<T>) new OnDemandPlayerRenderer(
                context,
                useSlimModel,
                () -> (EntityRenderer<AbstractClientPlayer>) original.call(instance, context)
        );
    }
}
