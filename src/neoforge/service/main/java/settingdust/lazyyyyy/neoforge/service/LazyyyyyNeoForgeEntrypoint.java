package settingdust.lazyyyyy.neoforge.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig;
import settingdust.lazyyyyy.bootstrap.faster_mixin.FasterMixinEntrypoint;
import settingdust.lazyyyyy.bootstrap.faster_module_resolver.FasterModuleResolverEntrypoint;
import settingdust.lazyyyyy.bootstrap.service.ModLauncherBoot;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.util.LoaderPredicates;
import settingdust.preloading_tricks.util.class_transform.ClassTransformBootstrap;

import java.net.URISyntaxException;
import java.nio.file.Path;

public class LazyyyyyNeoForgeEntrypoint implements PreloadingEntrypoint {
    private static final Logger LOGGER = LogManager.getLogger("Lazyyyyy");

    public LazyyyyyNeoForgeEntrypoint() throws URISyntaxException, ReflectiveOperationException {
        if (LoaderPredicates.NeoForge.test()) {
            Class.forName("settingdust.lazyyyyy.bootstrap.neoforge.service.FancyEntrypoint").getMethod("init").invoke(null);
            return;
        }
        if (!LoaderPredicates.NeoForgeModLauncher.test()) return;
        var config = LazyyyyyEarlyConfig.instance();
        config.load();
        new FasterModuleResolverEntrypoint();

        var root = Path.of(getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
        ModLauncherBoot.registerDependencySource(root);
        var loader = getClass().getClassLoader();
        if (config.isFeatureEnabled(LazyyyyyEarlyConfig.FASTER_MIXIN)) {
            ModLauncherBoot.inject(root.resolve("boot/forge-like/lazyyyyy-mixin-boot.jar"));
            FasterMixinEntrypoint.init(loader, LOGGER::info);
            ClassTransformBootstrap.INSTANCE.addConfig("lazyyyyy.neoforge.classtransform.json", loader);
        }
    }
}
