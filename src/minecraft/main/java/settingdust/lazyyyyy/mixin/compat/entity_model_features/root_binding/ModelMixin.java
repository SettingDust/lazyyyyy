package settingdust.lazyyyyy.mixin.compat.entity_model_features.root_binding;

import net.minecraft.client.model.Model;
import org.spongepowered.asm.mixin.Mixin;
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;
import settingdust.lazyyyyy.minecraft.RequiresMinecraft;
import settingdust.lazyyyyy.minecraft.RequiresMod;

// Marker for RootBindingPatch in LazyyyyyMixinPlugin.postApply.
@RequiresMinecraft({MinecraftVersion.V1_20_1, MinecraftVersion.V1_21})
@RequiresMod("entity_model_features")
@Mixin(value = Model.class, priority = 500)
abstract class ModelMixin {}
