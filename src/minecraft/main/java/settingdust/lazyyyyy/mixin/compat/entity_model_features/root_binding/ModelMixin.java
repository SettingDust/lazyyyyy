package settingdust.lazyyyyy.mixin.compat.entity_model_features.root_binding;

import net.minecraft.client.model.Model;
import org.spongepowered.asm.mixin.Mixin;

// Marker for RootBindingPatch in LazyyyyyMixinPlugin.postApply.
@Mixin(value = Model.class, priority = 500)
abstract class ModelMixin {}
