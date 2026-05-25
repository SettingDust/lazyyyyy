package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import org.apache.logging.log4j.LogManager
import settingdust.lazyyyyy.minecraft.LazyEntityRenderersConfig

enum class LazyRendererPlatform {
    FABRIC,
    FORGE,
    NEOFORGE,
    UNKNOWN
}

object LazyEntityRenderers {
    private val logger = LogManager.getLogger()

    @Volatile
    private var bootstrappedPlatform: LazyRendererPlatform? = null

    fun bootstrap(platform: LazyRendererPlatform = LazyRendererPlatform.UNKNOWN) {
        val existing = bootstrappedPlatform
        if (existing != null) {
            if (existing != platform && platform != LazyRendererPlatform.UNKNOWN) {
                logger.debug("Lazy entity renderers already bootstrapped for {}, ignoring {}", existing, platform)
            }
            return
        }

        synchronized(this) {
            if (bootstrappedPlatform != null) return
            bootstrappedPlatform = platform

            if (!LazyRendererFeatureConfig.enabled) {
                logger.debug("Lazy entity renderers are disabled by config")
                return
            }

            // Ensure fzzy-config registers and loads the config before first renderer reload
            @Suppress("UNUSED_EXPRESSION")
            LazyEntityRenderersConfig.excludedEntityTypes

            logger.info(
                "Bootstrapping lazy entity renderers on {} (entity={}, block_entity={}, player={}, strict_compat={})",
                platform,
                RendererCompatPolicy.entityMode(),
                RendererCompatPolicy.blockEntityMode(),
                RendererCompatPolicy.playerMode(),
                LazyRendererFeatureConfig.strictCompat
            )
        }
    }
}
