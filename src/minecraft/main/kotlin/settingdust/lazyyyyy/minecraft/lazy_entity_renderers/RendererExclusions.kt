package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import settingdust.lazyyyyy.util.LoaderAdapter

object RendererExclusions {
    private val config by lazy {
        if (LoaderAdapter.getInstance().isModLoaded("fzzy_config")) LazyEntityRenderersConfig.register() else null
    }

    fun allowsEntity(id: Any?) = id == null || config?.excludedEntityTypes?.none { it.toString() == id.toString() } != false

    fun allowsBlockEntity(id: Any?) = id == null || config?.excludedBlockEntityTypes?.none { it.toString() == id.toString() } != false
}
