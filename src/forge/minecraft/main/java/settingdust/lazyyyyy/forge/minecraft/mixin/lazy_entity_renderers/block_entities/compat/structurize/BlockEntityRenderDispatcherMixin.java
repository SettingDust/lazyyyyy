package settingdust.lazyyyyy.forge.minecraft.mixin.lazy_entity_renderers.block_entities.compat.structurize;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.lazyyyyy.forge.minecraft.StructurizeRenderer;
import settingdust.lazyyyyy.minecraft.RequiresMod;

@RequiresMod("structurize")
@Mixin(BlockEntityRenderDispatcher.class)
abstract class BlockEntityRenderDispatcherMixin {
    // Clear the old instance before an eager provider can publish its replacement.
    @Inject(method = "onResourceManagerReload", at = @At("HEAD"))
    private void lazyyyyy$resetTagSubstitution(CallbackInfo ci) {
        Runnable reset = StructurizeRenderer.getBeforeReload();
        if (reset != null) reset.run();
    }
}
