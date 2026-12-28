package probe.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonDeserializationContext;
import java.lang.reflect.Type;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import probe.ClientProbe;
import software.bernie.geckolib.loading.json.typeadapter.BakedAnimationsAdapter;
import software.bernie.geckolib.loading.object.BakedAnimations;

@Mixin(value = BakedAnimationsAdapter.class, remap = false)
public class LoaderMixin {
    @Inject(method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lsoftware/bernie/geckolib/loading/object/BakedAnimations;", at = @At("HEAD"), require = 1)
    private void count(JsonElement json, Type type, JsonDeserializationContext context, CallbackInfoReturnable<BakedAnimations> ci) {
        if (json.isJsonObject() && json.getAsJsonObject().has("animation.geckoprobe.bake_counter")) ClientProbe.loads.incrementAndGet();
    }
}
