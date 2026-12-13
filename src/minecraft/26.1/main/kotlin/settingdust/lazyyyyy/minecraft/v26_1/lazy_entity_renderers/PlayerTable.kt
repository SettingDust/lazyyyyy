package settingdust.lazyyyyy.minecraft.v26_1.lazy_entity_renderers

import java.util.function.Supplier
import settingdust.lazyyyyy.Lazyyyyy
import settingdust.lazyyyyy.minecraft.util.Event
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.*

object PlayerTable {
    private val noPlayerRendererEvent = Event<(SkinKey, PlayerRendererValue) -> Unit> { _ -> { _, _ -> } }

    @JvmStatic
    fun created(players: Map<*, *>): Map<*, *> {
        @Suppress("UNCHECKED_CAST")
        val typedPlayers = players as Map<SkinKey, PlayerRendererValue>
        typedPlayers.forEach { (key, renderer) -> RendererEvents.PLAYER_RENDERER_CREATED.invoker(key, renderer) }
        return players
    }

    @JvmStatic
    fun create(createRenderers: Supplier<Map<*, *>>): Map<SkinKey, PlayerRendererValue> {
        val created by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
            @Suppress("UNCHECKED_CAST")
            val renderers = createRenderers.get() as Map<SkinKey, PlayerRendererValue>
            renderers.forEach { (key, renderer) -> RendererEvents.PLAYER_RENDERER_CREATED.invoker(key, renderer) }
            renderers
        }
        val providers = linkedMapOf(SkinKey.WIDE to SkinKey.WIDE, SkinKey.SLIM to SkinKey.SLIM)
        return LazyRendererMap.create(
            "player", providers, { true }, noPlayerRendererEvent, { Lazyyyyy.LOGGER.warn(it) }
        ) { model -> checkNotNull(created[model]) { "No player renderer registered for $model" } }
    }
}
