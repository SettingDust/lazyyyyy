package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import settingdust.lazyyyyy.bootstrap.util.LoaderAdapter

object RendererExclusions {
    private val config by lazy {
        if (LoaderAdapter.getInstance().isModLoaded("fzzy_config")) LazyEntityRenderersConfig.register() else null
    }

    fun entities() = RendererExclusionSnapshot(config?.excludedEntityTypes)
    fun blockEntities() = RendererExclusionSnapshot(config?.excludedBlockEntityTypes)

    fun allowsEntity(id: Any?) = id == null || entities().allows(id) { it }
    fun allowsBlockEntity(id: Any?) = id == null || blockEntities().allows(id) { it }
}
