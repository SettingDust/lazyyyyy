package settingdust.lazyyyyy.mixin.minecraft.v26.lazy_entity_renderers.async;

import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;
import settingdust.lazyyyyy.minecraft.RequiresMinecraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererQueue;

@RequiresMinecraft(MinecraftVersion.V26_1)
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Shadow
    @Final
    private EntityRenderDispatcher entityRenderDispatcher;

    @Unique
    private static boolean lazyyyyy$ready(EntityRenderDispatcher dispatcher, Entity entity) {
        return RendererQueue.ready(((DispatcherAccessor) dispatcher).lazyyyyy$renderers(), entity.getType());
    }

    @WrapOperation(
            method = "extractVisibleEntities", require = 1, at = @At(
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

    // A vehicle carrying the local player can bypass shouldRender. Do not extract a pending renderer.
    @WrapOperation(
            method = "extractVisibleEntities", require = 1, at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hasIndirectPassenger(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean lazyyyyy$vehicle(Entity entity, Entity passenger, Operation<Boolean> original) {
        return original.call(entity, passenger) && lazyyyyy$ready(entityRenderDispatcher, entity);
    }
}
