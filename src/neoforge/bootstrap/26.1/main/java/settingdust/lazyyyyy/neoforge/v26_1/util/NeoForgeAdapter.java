package settingdust.lazyyyyy.neoforge.v26_1.util;

import net.neoforged.fml.loading.FMLLoader;
import settingdust.lazyyyyy.util.MinecraftVersion;

public class NeoForgeAdapter implements settingdust.lazyyyyy.neoforge.util.NeoForgeAdapter {
    public NeoForgeAdapter() {
        MinecraftVersion.V261.requireCurrent();
    }

    @Override
    public net.neoforged.api.distmarker.Dist getDist() {
        return FMLLoader.getCurrent().getDist();
    }
}
