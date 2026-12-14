package settingdust.lazyyyyy.minecraft.v26_1.lazy_entity_renderers

import java.util.function.Supplier
import settingdust.lazyyyyy.bootstrap.Lazyyyyy
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.BatchRendererMap

object PlayerTable {
    @JvmStatic
    fun created(players: Map<*, *>): Map<*, *> {
        @Suppress("UNCHECKED_CAST")
        val typedPlayers = players as Map<SkinKey, PlayerRendererValue>
        typedPlayers.forEach { (key, renderer) -> RendererEvents.PLAYER_RENDERER_CREATED.invoker(key, renderer) }
        return players
    }

    @JvmStatic
    @Suppress("UNCHECKED_CAST")
    fun create(createRenderers: Supplier<Map<*, *>>): Map<SkinKey, PlayerRendererValue> =
        BatchRendererMap(
            "player", setOf(SkinKey.WIDE, SkinKey.SLIM), { Lazyyyyy.LOGGER.warn(it) },
            { createRenderers.get() as Map<SkinKey, PlayerRendererValue> },
            { created(it) }
        )
}
