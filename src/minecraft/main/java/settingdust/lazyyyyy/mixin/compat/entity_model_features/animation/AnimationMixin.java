package settingdust.lazyyyyy.mixin.compat.entity_model_features.animation;

import java.util.regex.Matcher;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import traben.entity_model_features.models.jem_objects.EMFJemData;

@RequiresMod("entity_model_features")
@Mixin(value = EMFJemData.class, remap = false)
abstract class AnimationMixin {
    @Definition(id = "THIS", field = "Ltraben/entity_model_features/models/jem_objects/EMFJemData;THIS:Ljava/util/regex/Pattern;")
    @Definition(id = "matcher", method = "Ljava/util/regex/Pattern;matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;")
    @Definition(id = "replaceAll", method = "Ljava/util/regex/Matcher;replaceAll(Ljava/lang/String;)Ljava/lang/String;")
    @Expression("THIS.matcher(?).replaceAll(?)")
    @WrapOperation(method = "processAnimAndKeyString(Ltraben/entity_model_features/models/jem_objects/EMFPartData;Ljava/lang/String;)Ljava/lang/String;",
            at = @At("MIXINEXTRAS:EXPRESSION"), require = 0, allow = 1)
    private static String lazyyyyy$this(Matcher matcher, String replacement, Operation<String> original,
            @Local(index = 2) String text) {
        return text.contains("this") ? original.call(matcher, replacement) : text;
    }

    @Definition(id = "PART", field = "Ltraben/entity_model_features/models/jem_objects/EMFJemData;PART:Ljava/util/regex/Pattern;")
    @Definition(id = "matcher", method = "Ljava/util/regex/Pattern;matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;")
    @Definition(id = "replaceAll", method = "Ljava/util/regex/Matcher;replaceAll(Ljava/lang/String;)Ljava/lang/String;")
    @Expression("PART.matcher(?).replaceAll(?)")
    @WrapOperation(method = "processAnimAndKeyString(Ltraben/entity_model_features/models/jem_objects/EMFPartData;Ljava/lang/String;)Ljava/lang/String;",
            at = @At("MIXINEXTRAS:EXPRESSION"), require = 0, allow = 1)
    private static String lazyyyyy$part(Matcher matcher, String replacement, Operation<String> original,
            @Local(index = 2) String text) {
        return text.contains("part") ? original.call(matcher, replacement) : text;
    }
}
