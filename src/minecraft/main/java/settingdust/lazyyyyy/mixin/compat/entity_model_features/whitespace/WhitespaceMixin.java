package settingdust.lazyyyyy.mixin.compat.entity_model_features.whitespace;

import java.util.regex.Matcher;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import settingdust.lazyyyyy.minecraft.entity_model_features.EntityModelFeatures;
import traben.entity_model_features.models.jem_objects.EMFJemData;

@RequiresMod("entity_model_features")
@Mixin(value = EMFJemData.class, remap = false)
abstract class WhitespaceMixin {
    @Definition(id = "WHITESPACE", field = "Ltraben/entity_model_features/models/jem_objects/EMFJemData;WHITESPACE:Ljava/util/regex/Pattern;")
    @Definition(id = "matcher", method = "Ljava/util/regex/Pattern;matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;")
    @Definition(id = "replaceAll", method = "Ljava/util/regex/Matcher;replaceAll(Ljava/lang/String;)Ljava/lang/String;")
    @Expression("WHITESPACE.matcher(?).replaceAll(?)")
    @WrapOperation(method = "processAnimAndKeyString(Ltraben/entity_model_features/models/jem_objects/EMFPartData;Ljava/lang/String;)Ljava/lang/String;",
            at = @At("MIXINEXTRAS:EXPRESSION"), require = 0, allow = 1)
    private static String lazyyyyy$whitespace(Matcher matcher, String replacement, Operation<String> original,
            @Local(argsOnly = true) String text) {
        return EntityModelFeatures.removeWhitespace(text.trim());
    }
}
