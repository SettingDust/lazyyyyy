package settingdust.lazyyyyy.minecraft.v21_1.lazy_entity_renderers

import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import settingdust.lazyyyyy.bootstrap.Lazyyyyy
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.*

object PlayerTable {
    @JvmStatic
    fun create(
        providers: Map<SkinKey, EntityRendererProvider<AbstractClientPlayer>>,
        context: EntityRendererProvider.Context
    ): Map<SkinKey, PlayerRendererValue> {
        val defer = LazyRendererFeatureConfig.players
        return LazyRendererMap.create("player", providers, { defer }, RendererEvents.PLAYER_RENDERER_CREATED,
            { Lazyyyyy.LOGGER.warn(it) }) { it.create(context) }
    }

    @JvmStatic
    @Suppress("UNCHECKED_CAST")
    fun notifyCreated(renderers: Map<*, *>) {
        val created = RendererEvents.PLAYER_RENDERER_CREATED.invoker
        (renderers as Map<SkinKey, PlayerRendererValue>).forEach { (key, renderer) -> created(key, renderer) }
    }
}
