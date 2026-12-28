package settingdust.lazyyyyy.mixin.minecraft.v20.lazy_entity_renderers.entities.compat.botania;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererFeatureConfig;
import vazkii.botania.client.render.entity.GaiaGuardianRenderer;

@RequiresMod("botania")
@Mixin(value = GaiaGuardianRenderer.class, remap = false)
abstract class GaiaGuardianRendererMixin {
    // ArmorModels.get owns initialization even if Gaia is constructed on a worker.
    @WrapWithCondition(method = "<init>", require = 1, at = @At(value = "INVOKE",
            target = "Lvazkii/botania/client/model/armor/ArmorModels;init(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)V"))
    private boolean lazyyyyy$initArmorWithGaia(EntityRendererProvider.Context context) {
        return !LazyRendererFeatureConfig.INSTANCE.getEntities();
    }
}
