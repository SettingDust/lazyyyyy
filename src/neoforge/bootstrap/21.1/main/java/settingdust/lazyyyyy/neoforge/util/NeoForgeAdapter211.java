package settingdust.lazyyyyy.neoforge.util;

import net.neoforged.fml.loading.FMLLoader;
import settingdust.lazyyyyy.util.MinecraftVersion;

public class NeoForgeAdapter211 implements NeoForgeAdapter {
    public NeoForgeAdapter211() {
        MinecraftVersion.V1211.requireCurrent();
    }

    @Override
    public net.neoforged.api.distmarker.Dist getDist() {
        return FMLLoader.getDist();
    }
}