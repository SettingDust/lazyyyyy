package settingdust.lazyyyyy.fabric

import com.pixelstorm.better_log4j_config.BetterLog4jConfig
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.impl.util.log.Log
import net.fabricmc.loader.impl.util.log.LogCategory
import org.apache.logging.log4j.LogManager
import settingdust.lazyyyyy.bootstrap.Lazyyyyy
import settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig
import settingdust.lazyyyyy.fabric.config.FabricEarlyConfig
import settingdust.lazyyyyy.fabric.transformer.better_log4j_config.earlier_init.BetterLog4jConfigTransformer
import java.util.function.Consumer
import settingdust.lazyyyyy.bootstrap.faster_module_resolver.FasterModuleResolverEntrypoint
import settingdust.lazyyyyy.bootstrap.util.UcpClassLoaderInjector
import settingdust.preloading_tricks.api.PreloadingEntrypoint
import settingdust.preloading_tricks.util.class_transform.ClassTransformBootstrap
import kotlin.io.path.listDirectoryEntries

class LazyyyyyFabricEntrypoint : PreloadingEntrypoint {
    companion object {
        private val logger = LogManager.getLogger("Lazyyyyy")
        private val logCategory = LogCategory.create("Lazyyyyy")
    }

    init {
        val config = LazyyyyyEarlyConfig.instance()

        config.registerDisableCondition(
            LazyyyyyEarlyConfig.FASTER_MODULE_RESOLVER,
            { true },  // always disabled on fabric
            "fabric has no usage of java module"
        )

        // Load configuration after registering conditions
        config.load()

        // Initialize Fabric-specific config
        val fabricConfig = FabricEarlyConfig.instance()
        fabricConfig.load()

        if (fabricConfig.isFeatureEnabled(FabricEarlyConfig.BETTER_LOG4J_CONFIG_EARLIER_INIT)) {
            Lazyyyyy.LOGGER.info("Applying ${FabricEarlyConfig.BETTER_LOG4J_CONFIG_EARLIER_INIT}");
            BetterLog4jConfig().onPreLaunch()
            ClassTransformBootstrap.INSTANCE.transformerManager.addTransformer(BetterLog4jConfigTransformer::class.qualifiedName!!)
        }

        FasterModuleResolverEntrypoint()
        if (config.isFeatureEnabled(LazyyyyyEarlyConfig.FASTER_MIXIN)) {
            val mod = FabricLoader.getInstance().getModContainer("${Lazyyyyy.ID}_container").orElseThrow()
            val bootJars = mod.findPath("boot").orElseThrow().listDirectoryEntries("*.jar")
            val appLoader = ClassLoader.getSystemClassLoader()
            for (path in bootJars) UcpClassLoaderInjector.inject(path, appLoader)
            logger.info("Injected {} jars into app class loader", bootJars.size)
            logger.debug("Injected jars: {}", bootJars)

            // Transformed Mixin classes read static config from the app-loader copy. A direct
            // call can initialize the mod-loader copy instead, leaving the one Mixin reads unset.
            Class.forName("settingdust.lazyyyyy.bootstrap.faster_mixin.FasterMixinEntrypoint", true, appLoader)
                .getMethod("init", ClassLoader::class.java, Consumer::class.java)
                .invoke(null, javaClass.classLoader, Consumer<String> { Log.info(logCategory, it) })
            ClassTransformBootstrap.INSTANCE.addConfig("lazyyyyy.fabric.faster_mixin.classtransform.json", javaClass.classLoader)
        }

        ClassTransformBootstrap.INSTANCE.addConfig("lazyyyyy.fabric.classtransform.json")
    }
}