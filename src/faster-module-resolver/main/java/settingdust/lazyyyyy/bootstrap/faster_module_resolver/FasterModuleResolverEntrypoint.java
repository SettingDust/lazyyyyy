package settingdust.lazyyyyy.bootstrap.faster_module_resolver;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.util.class_transform.ClassTransformBootstrap;

public class FasterModuleResolverEntrypoint implements PreloadingEntrypoint {
    private static final Logger LOGGER = LogManager.getLogger("Lazyyyyy");

    public FasterModuleResolverEntrypoint() {
        if (!LazyyyyyEarlyConfig.instance().isFeatureEnabled(LazyyyyyEarlyConfig.FASTER_MODULE_RESOLVER)) {
            return;
        }
        int javaVersion = Runtime.version().feature();
        if (javaVersion != 17 && javaVersion != 21) return;

        LOGGER.info("Applying " + LazyyyyyEarlyConfig.FASTER_MODULE_RESOLVER);

        ClassTransformBootstrap.INSTANCE.addConfig(
                "lazyyyyy.faster_module_resolver.classtransform.json",
                FasterModuleResolverEntrypoint.class.getClassLoader());
    }
}
