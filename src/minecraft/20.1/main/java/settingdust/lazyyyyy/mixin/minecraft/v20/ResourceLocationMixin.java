package settingdust.lazyyyyy.mixin.minecraft.v20;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import settingdust.lazyyyyy.bootstrap.util.CommonIdentifier;

@Mixin(ResourceLocation.class)
abstract class ResourceLocationMixin implements CommonIdentifier {
    @Shadow public abstract String getNamespace();
    @Shadow public abstract String getPath();

    @Override
    public String namespace() {
        return getNamespace();
    }

    @Override
    public String path() {
        return getPath();
    }
}
