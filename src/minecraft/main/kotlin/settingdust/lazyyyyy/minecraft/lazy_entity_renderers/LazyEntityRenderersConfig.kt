package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.config.Config
import settingdust.lazyyyyy.Lazyyyyy
import settingdust.lazyyyyy.util.ServiceLoaderUtil

interface LazyEntityRenderersConfig {
    companion object :
        LazyEntityRenderersConfig by ConfigApi.registerAndLoadConfig({
            ServiceLoaderUtil.findService(
                LazyEntityRenderersConfig::class.java
            ) as Config
        }) as LazyEntityRenderersConfig {
            val ID = Lazyyyyy.id("lazy_entity_renderers")
        }

    var excludedEntityTypes: Iterable<*>

    var excludedBlockEntityTypes: Iterable<*>
}