package settingdust.lazyyyyy.mixin.minecraft.lazy_entity_renderers.async;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererGeneration;

@Mixin(ReloadableResourceManager.class)
abstract class ReloadableResourceManagerMixin {
    @Inject(method = "createReload", at = @At("HEAD"), require = 1)
    private void lazyyyyy$beforeReload(CallbackInfoReturnable<ReloadInstance> ci) {
        lazyyyyy$retireRenderers();
    }

    @Inject(method = "close()V", at = @At("HEAD"), require = 1, remap = false)
    private void lazyyyyy$beforeClose(CallbackInfo ci) {
        lazyyyyy$retireRenderers();
    }

    @Unique
    private void lazyyyyy$retireRenderers() {
        Minecraft client = Minecraft.getInstance();
        if (client != null && client.getResourceManager() == (Object) this) RendererGeneration.retire();
    }
}
