package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.config.Config
import settingdust.lazyyyyy.bootstrap.Lazyyyyy
import settingdust.lazyyyyy.bootstrap.util.ServiceLoaderUtil

interface LazyEntityRenderersConfig {
    companion object {
        val ID by lazy { Lazyyyyy.id("lazy_entity_renderers") }

        fun register() = ConfigApi.registerAndLoadConfig({
            ServiceLoaderUtil.findService(LazyEntityRenderersConfig::class.java) as Config
        }) as LazyEntityRenderersConfig
    }

    var excludedEntityTypes: Iterable<*>

    var excludedBlockEntityTypes: Iterable<*>
}