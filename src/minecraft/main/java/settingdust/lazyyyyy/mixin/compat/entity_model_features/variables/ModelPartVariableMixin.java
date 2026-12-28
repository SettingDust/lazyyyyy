package settingdust.lazyyyyy.mixin.compat.entity_model_features.variables;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import settingdust.lazyyyyy.minecraft.entity_model_features.EntityModelFeatures;
import traben.entity_model_features.models.animation.math.variables.factories.ModelPartVariableFactory;

@RequiresMod("entity_model_features")
@Mixin(value = ModelPartVariableFactory.class, remap = false)
abstract class ModelPartVariableMixin {
    @WrapOperation(method = "createsThisVariable(Ljava/lang/String;)Z", require = 0, allow = 1,
            at = @At(value = "INVOKE", target = "Ljava/lang/String;matches(Ljava/lang/String;)Z"))
    private boolean lazyyyyy$matches(String name, String regex, Operation<Boolean> original) {
        return EntityModelFeatures.PART.matcher(name).matches();
    }
}
