package settingdust.lazyyyyy.mixin.minecraft.v26.lazy_entity_renderers.async;

import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;
import settingdust.lazyyyyy.minecraft.RequiresMinecraft;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererQueue;

@RequiresMinecraft({MinecraftVersion.V26_2, MinecraftVersion.V26_4})
@Mixin(LevelExtractor.class)
abstract class LevelExtractorMixin {
    @Shadow @Final private LevelRenderer levelRenderer;

    // After the null-level guard, before either shouldRender or the passenger fallback.
    // The trailing arguments of isEntityVisible and shouldRender changed in 26.3.
    @Inject(method = "isEntityVisible", cancellable = true, require = 1, allow = 1,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;entityRenderDispatcher()Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;"))
    private void lazyyyyy$checkRenderer(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) Entity entity) {
        var dispatcher = (DispatcherAccessor) levelRenderer.entityRenderDispatcher();
        if (!RendererQueue.ready(dispatcher.lazyyyyy$renderers(), entity.getType())) cir.setReturnValue(false);
    }
}
