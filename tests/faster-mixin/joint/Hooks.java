package test;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(fixture.Target.class)
public class Hooks {
    @Shadow public int count;

    @Inject(method = "<init>", at = @At("RETURN"), cancellable = true, require = 1)
    private void hit(CallbackInfo ci) {
        count++;
    }
}
