package settingdust.lazyyyyy.neoforge.util;

import net.neoforged.fml.loading.LoadingModList;

import java.nio.file.Path;

public class LoaderAdapter implements settingdust.lazyyyyy.util.LoaderAdapter {
    @Override
    public boolean isClient() {
        return NeoForgeAdapter.getInstance().getDist().isClient();
    }

    @Override
    public Path gameDir() {
        return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }
}
