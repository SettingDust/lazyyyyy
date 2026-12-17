package settingdust.lazyyyyy.bootstrap.neoforge.service;

import net.neoforged.fml.loading.FMLLoader;
import settingdust.lazyyyyy.bootstrap.Lazyyyyy;
import settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig;
import settingdust.lazyyyyy.bootstrap.faster_mixin.FasterMixinEntrypoint;
import settingdust.preloading_tricks.forgelike.UcpClassLoaderInjector;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Objects;

public final class FancyEntrypoint {
    private FancyEntrypoint() {}

    public static void init() throws URISyntaxException {
        var config = LazyyyyyEarlyConfig.instance();
        config.load();
        if (!config.isFeatureEnabled(LazyyyyyEarlyConfig.FASTER_MIXIN)) return;

        var root = Path.of(FancyEntrypoint.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        String entry = "boot/forge-like/lazyyyyy-mixin-boot.jar";
        UcpClassLoaderInjector.inject(root, "boot/forge-like", entry,
                () -> Objects.requireNonNull(FancyEntrypoint.class.getResourceAsStream("/" + entry)),
                FMLLoader.class.getClassLoader());
        FasterMixinEntrypoint.init(FancyEntrypoint.class.getClassLoader(), Lazyyyyy.LOGGER::info);
    }
}
