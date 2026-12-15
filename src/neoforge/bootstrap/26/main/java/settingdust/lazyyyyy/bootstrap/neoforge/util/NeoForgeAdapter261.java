package settingdust.lazyyyyy.bootstrap.neoforge.util;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;

public class NeoForgeAdapter261 implements NeoForgeAdapter {
    public NeoForgeAdapter261() {
        MinecraftVersion.V26.requireCurrent();
    }

    @Override
    public Dist getDist() {
        return FMLLoader.getCurrent().getDist();
    }
}