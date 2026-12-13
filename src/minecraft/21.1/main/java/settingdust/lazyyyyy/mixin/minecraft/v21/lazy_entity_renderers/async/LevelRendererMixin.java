package settingdust.lazyyyyy.mixin.minecraft.v21.lazy_entity_renderers.async;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.lazyyyyy.minecraft.v21_1.lazy_entity_renderers.AsyncRenderers;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Shadow
    @Final
    private EntityRenderDispatcher entityRenderDispatcher;

    @Unique
    private static boolean lazyyyyy$ready(EntityRenderDispatcher dispatcher, Entity entity) {
        return AsyncRenderers.ready(((DispatcherAccessor) dispatcher).lazyyyyy$renderers(), entity.getType());
    }

    @WrapOperation(
            method = "renderLevel", require = 1, at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z"))
    private boolean lazyyyyy$visible(
            EntityRenderDispatcher dispatcher,
            Entity entity,
            Frustum frustum,
            double x,
            double y,
            double z,
            Operation<Boolean> original) {
        return lazyyyyy$ready(dispatcher, entity) && original.call(dispatcher, entity, frustum, x, y, z);
    }

    // Passengers can bypass shouldRender. Stop before the light lookup also asks for the renderer.
    @Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true, require = 1)
    private void lazyyyyy$draw(
            Entity entity,
            double x,
            double y,
            double z,
            float tick,
            PoseStack pose,
            MultiBufferSource buffers,
            CallbackInfo ci) {
        if (!lazyyyyy$ready(entityRenderDispatcher, entity)) ci.cancel();
    }
}
