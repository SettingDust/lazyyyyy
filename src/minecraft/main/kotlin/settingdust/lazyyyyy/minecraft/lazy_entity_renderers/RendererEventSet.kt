package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.entity.BlockEntityType
import settingdust.lazyyyyy.minecraft.util.Event
import settingdust.lazyyyyy.bootstrap.util.ServiceLoaderUtil

interface RendererEventSet {
    companion object : RendererEventSet by ServiceLoaderUtil.findService(RendererEventSet::class.java)

    val events: RendererEvents<*, *, *, *>
}

class RendererEvents<E, B, K, P> {
    val ENTITY_RENDERER_CREATED = created<EntityType<*>, E>()
    val BLOCK_ENTITY_RENDERER_CREATED = created<BlockEntityType<*>, B>()
    val PLAYER_RENDERER_CREATED = created<K, P>()

    private fun <Key, R> created() = Event<(Key, R) -> Unit> { listeners ->
        { key, renderer -> listeners.forEach { it(key, renderer) } }
    }
}
