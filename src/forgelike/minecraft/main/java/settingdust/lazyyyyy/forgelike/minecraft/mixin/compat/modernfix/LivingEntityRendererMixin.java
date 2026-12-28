package settingdust.lazyyyyy.forgelike.minecraft.mixin.compat.modernfix;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererConstruction;

@RequiresMod("modernfix")
@Mixin(value = LivingEntityRenderer.class, priority = 1100)
abstract class LivingEntityRendererMixin {
    // Runs before subclass constructors install their layers.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void lazyyyyy$bindRenderer(CallbackInfo ci) {
        RendererConstruction.constructed(this);
    }

    @TargetHandler(
        mixin = "org.embeddedt.modernfix.common.mixin.safety.LivingEntityRendererMixin",
        name = "handleOffThreadLayerAdd",
        prefix = "wrapMethod"
    )
    @ModifyExpressionValue(
        method = "@MixinSquared:Handler",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isSameThread()Z"),
        require = 0 // Older ModernFix versions synchronize the list instead.
    )
    private boolean lazyyyyy$allowOwnLayer(boolean sameThread) {
        return sameThread || RendererConstruction.owns(this);
    }
}
