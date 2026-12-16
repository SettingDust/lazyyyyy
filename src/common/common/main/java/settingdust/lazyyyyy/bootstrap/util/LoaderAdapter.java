package settingdust.lazyyyyy.bootstrap.util;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;

import java.nio.file.Path;
import java.util.ServiceLoader;

public interface LoaderAdapter {
    Supplier<LoaderAdapter> INSTANCE = Suppliers.memoize(() -> ServiceLoaderUtil.findService(
            LoaderAdapter.class,
            ServiceLoader.load(LoaderAdapter.class, LoaderAdapter.class.getClassLoader()),
            ServiceLoaderUtil.DEFAULT_LOGGER));

    static LoaderAdapter getInstance() {
        return INSTANCE.get();
    }

    boolean isClient();

    Path gameDir();

    boolean isModLoaded(String modId);

    default Path getConfigDirectory() {
        return gameDir().resolve("config");
    }

    default Path getModsDirectory() {
        return gameDir().resolve("mods");
    }

    default boolean hasEarlyErrors() {
        return false;
    }
}
