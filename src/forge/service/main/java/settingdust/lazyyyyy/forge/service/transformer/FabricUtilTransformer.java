package settingdust.lazyyyyy.forge.service.transformer;

import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CModifyConstant;

@CTransformer(name = "org.spongepowered.asm.mixin.FabricUtil")
public final class FabricUtilTransformer {
    @CShadow
    public static int COMPATIBILITY_0_14_0;

    @CModifyConstant(
            method = "getCompatibility(Lorg/spongepowered/asm/mixin/extensibility/IMixinConfig;)I",
            intValue = 17005) // FabricUtil.COMPATIBILITY_LATEST in the bundled Mixin
    private static int lazyyyyy$defaultCompatibility() {
        return COMPATIBILITY_0_14_0;
    }
}
