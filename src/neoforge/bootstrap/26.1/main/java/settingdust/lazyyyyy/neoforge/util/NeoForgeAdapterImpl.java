package settingdust.lazyyyyy.neoforge.util;

import net.neoforged.fml.loading.FMLLoader;
import settingdust.lazyyyyy.util.MinecraftVersion;

public class NeoForgeAdapterImpl implements NeoForgeAdapter {
    public NeoForgeAdapterImpl() {
        MinecraftVersion.V261.requireCurrent();
    }

    @Override
    public net.neoforged.api.distmarker.Dist getDist() {
        return FMLLoader.getCurrent().getDist();
    }
}