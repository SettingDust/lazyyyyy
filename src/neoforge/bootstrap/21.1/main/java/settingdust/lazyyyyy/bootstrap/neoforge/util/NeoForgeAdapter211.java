package settingdust.lazyyyyy.bootstrap.neoforge.util;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;

public class NeoForgeAdapter211 implements NeoForgeAdapter {
    public NeoForgeAdapter211() {
        MinecraftVersion.V1_21.requireCurrent();
    }

    @Override
    public Dist getDist() {
        return FMLLoader.getDist();
    }
}