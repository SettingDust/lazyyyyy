package settingdust.lazyyyyy.mixin.minecraft.v26;

import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import settingdust.lazyyyyy.bootstrap.util.CommonIdentifier;

@Mixin(Identifier.class)
abstract class IdentifierMixin implements CommonIdentifier {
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
