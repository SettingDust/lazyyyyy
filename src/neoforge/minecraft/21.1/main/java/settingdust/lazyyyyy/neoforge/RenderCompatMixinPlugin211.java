package settingdust.lazyyyyy.neoforge;

import net.neoforged.fml.loading.LoadingModList;
import settingdust.lazyyyyy.minecraft.LazyyyyyMixinPlugin;

import java.util.Map;

/** The merged NeoForge jar can be loaded by other Minecraft versions. */
public final class RenderCompatMixinPlugin211 extends LazyyyyyMixinPlugin {
    private static final Map<String, String> VERSIONS = Map.of(
            "wariumce", "1.0.4", "kubejs", "2101.7.2-build.381",
            "stellarview", "0.5.3");

    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        var mods = LoadingModList.get();
        if (mods == null) return false;
        var minecraft = mods.getModFileById("minecraft");
        if (minecraft == null || !"1.21.1".equals(minecraft.versionString())) return false;
        String prefix = getMixinPackage() + ".render.";
        if (!mixin.startsWith(prefix)) return false;
        int end = mixin.indexOf('.', prefix.length());
        if (end == -1) return false;
        String id = mixin.substring(prefix.length(), end);
        String expected = VERSIONS.get(id);
        if (expected == null) return false;
        var file = mods.getModFileById(id);
        return file != null && expected.equals(file.versionString()) && super.shouldApplyMixin(target, mixin);
    }
}
