package settingdust.lazyyyyy.mixin.minecraft.v20.lazy_entity_renderers.entities.compat.botania;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import settingdust.lazyyyyy.minecraft.v20_1.lazy_entity_renderers.BotaniaArmorModels;
import vazkii.botania.client.model.armor.ArmorModels;

@RequiresMod("botania")
@Mixin(value = ArmorModels.class, remap = false)
abstract class ArmorModelsMixin {
    @Inject(method = "get", at = @At("HEAD"), require = 1)
    private static void lazyyyyy$loadArmor(CallbackInfoReturnable<?> cir) {
        BotaniaArmorModels.INSTANCE.ensureLoaded(ArmorModels::init);
    }
}
