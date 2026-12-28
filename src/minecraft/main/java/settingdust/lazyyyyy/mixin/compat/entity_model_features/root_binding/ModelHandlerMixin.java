package settingdust.lazyyyyy.mixin.compat.entity_model_features.root_binding;

import org.spongepowered.asm.mixin.Mixin;
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;
import settingdust.lazyyyyy.minecraft.RequiresMinecraft;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import traben.entity_model_features.models.EMFModelHandler;

// Marker for RootBindingPatch in LazyyyyyMixinPlugin.postApply.
@RequiresMinecraft({MinecraftVersion.V1_20_1, MinecraftVersion.V1_21})
@RequiresMod("entity_model_features")
@Mixin(value = EMFModelHandler.class, priority = 500, remap = false)
abstract class ModelHandlerMixin {}
