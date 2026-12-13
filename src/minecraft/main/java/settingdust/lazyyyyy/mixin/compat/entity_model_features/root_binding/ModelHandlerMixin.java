package settingdust.lazyyyyy.mixin.compat.entity_model_features.root_binding;

import traben.entity_model_features.models.EMFModelHandler;
import org.spongepowered.asm.mixin.Mixin;

// Marker for RootBindingPatch in LazyyyyyMixinPlugin.postApply.
@Mixin(value = EMFModelHandler.class, priority = 500, remap = false)
abstract class ModelHandlerMixin {}
