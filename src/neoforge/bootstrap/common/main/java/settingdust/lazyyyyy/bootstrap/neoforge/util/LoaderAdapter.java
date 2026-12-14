package settingdust.lazyyyyy.bootstrap.neoforge.util;

import net.neoforged.fml.loading.LoadingModList;

import java.nio.file.Path;

public class LoaderAdapter implements settingdust.lazyyyyy.bootstrap.util.LoaderAdapter {
    public LoaderAdapter() throws ClassNotFoundException {
        // The universal JAR advertises both providers; reject the other loader before selection.
        Class.forName("net.neoforged.fml.loading.LoadingModList", false, getClass().getClassLoader());
    }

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
