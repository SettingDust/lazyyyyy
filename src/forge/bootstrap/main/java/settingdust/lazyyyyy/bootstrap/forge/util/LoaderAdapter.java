package settingdust.lazyyyyy.bootstrap.forge.util;

import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.LoadingModList;

public class LoaderAdapter implements settingdust.lazyyyyy.bootstrap.util.LoaderAdapter {
    public LoaderAdapter() throws ClassNotFoundException {
        // The universal JAR advertises both providers; reject the other loader before selection.
        Class.forName("net.minecraftforge.fml.loading.LoadingModList", false, getClass().getClassLoader());
    }

    @Override
    public boolean isClient() {
        return FMLLoader.getDist().isClient();
    }

    @Override
    public java.nio.file.Path gameDir() {
        return net.minecraftforge.fml.loading.FMLPaths.GAMEDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }
}
