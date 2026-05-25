package settingdust.lazyyyyy.minecraft

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.config.Config
import settingdust.lazyyyyy.util.ServiceLoaderUtil

interface LazyEntityRenderersConfig {
    companion object :
        LazyEntityRenderersConfig by ConfigApi.registerAndLoadConfig({ ServiceLoaderUtil.findService<LazyEntityRenderersConfig>() as Config }) as LazyEntityRenderersConfig

    var excludedEntityTypes: Iterable<*>

    var excludedBlockEntityTypes: Iterable<*>
}
