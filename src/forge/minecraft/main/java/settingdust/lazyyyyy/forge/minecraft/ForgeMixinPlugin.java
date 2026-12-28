package settingdust.lazyyyyy.forge.minecraft;

import net.minecraftforge.fml.loading.LoadingModList;
import settingdust.lazyyyyy.minecraft.LazyyyyyMixinPlugin;

public final class ForgeMixinPlugin extends LazyyyyyMixinPlugin {
    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        if (!super.shouldApplyMixin(target, mixin)) return false;
        if (!mixin.contains(".geckolib.animations.")) return true;
        if (!settingdust.lazyyyyy.bootstrap.util.MinecraftVersion.V1_20_1.isCurrent()) return false;
        var geckolib = LoadingModList.get().getModFileById("geckolib");
        return geckolib != null && "4.8.6".equals(geckolib.versionString());
    }
}
