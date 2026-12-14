package settingdust.lazyyyyy.minecraft.v20_1.lazy_entity_renderers

import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.*
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

class RendererEvents : RendererEventSet {
    init { MinecraftVersion.V1_20_1.requireCurrent() }

    override val events = RendererEvents<
        EntityRendererValue, BlockRendererValue, SkinKey, PlayerRendererValue>()

    companion object {
        @Suppress("UNCHECKED_CAST")
        private val current get() = RendererEventSet.events as settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererEvents<
            EntityRendererValue, BlockRendererValue, SkinKey, PlayerRendererValue>
        val ENTITY_RENDERER_CREATED get() = current.ENTITY_RENDERER_CREATED
        val BLOCK_ENTITY_RENDERER_CREATED get() = current.BLOCK_ENTITY_RENDERER_CREATED
        val PLAYER_RENDERER_CREATED get() = current.PLAYER_RENDERER_CREATED
    }
}
