package settingdust.lazyyyyy.mixin.compat.entity_model_features.arguments;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import settingdust.lazyyyyy.minecraft.entity_model_features.EntityModelFeatures;

import java.util.List;
import traben.entity_model_features.models.animation.math.expression_tree.MathMethod;

@RequiresMod("entity_model_features")
@Mixin(value = MathMethod.class, remap = false)
abstract class MathMethodMixin {
    @WrapMethod(method = "getArgsList(Ljava/lang/String;)Ljava/util/List;", require = 0)
    private static List<String> lazyyyyy$arguments(String input, Operation<List<String>> original) {
        return EntityModelFeatures.arguments(input);
    }
}
