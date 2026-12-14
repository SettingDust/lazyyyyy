package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.entity.BlockEntityType
import settingdust.lazyyyyy.bootstrap.Lazyyyyy
import settingdust.lazyyyyy.minecraft.util.Event

/** Return null for synchronous creation. Tasks must support takeover and retry,
 * produce the same renderer as create and avoid live resources, GPU and main-thread calls. */
interface RendererTaskOverride<R : Any> {
    fun prepareRenderer(context: EntityRendererProvider.Context): (() -> R)?
}

object RendererTableFactory {
    fun <P : Any, R : Any> entities(
        providers: Map<EntityType<*>, P>,
        context: EntityRendererProvider.Context,
        event: Event<(EntityType<*>, R) -> Unit>,
        id: (EntityType<*>) -> Any?,
        create: (P) -> R
    ): Map<EntityType<*>, R> {
        val exclusions = RendererExclusions.entities()
        val async = RendererPlugin.asyncEnabled
        return LazyRendererMap.createWithAsync(
            "entity", providers, { exclusions.allows(it, id) }, event, { Lazyyyyy.LOGGER.warn(it) },
            { provider -> prepare(async, provider, context) { create(provider) } }, create
        )
    }

    @Suppress("UNCHECKED_CAST")
    fun <R : Any> prepare(enabled: Boolean, provider: Any, context: EntityRendererProvider.Context, create: () -> R) =
        prepareRendererTask(enabled, provider as? RendererTaskOverride<R>, { it.prepareRenderer(context) }, create)

    fun <P, R : Any> blockEntities(
        providers: Map<BlockEntityType<*>, P>,
        event: Event<(BlockEntityType<*>, R) -> Unit>,
        id: (BlockEntityType<*>) -> Any?,
        create: (P) -> R
    ): Map<BlockEntityType<*>, R> {
        val exclusions = RendererExclusions.blockEntities()
        return LazyRendererMap.create(
            "block entity", providers, { exclusions.allows(it, id) }, event, { Lazyyyyy.LOGGER.warn(it) }, create
        )
    }

    @Suppress("UNCHECKED_CAST")
    fun <K : Any, R : Any> notifyCreated(renderers: Map<*, *>, event: Event<(K, R) -> Unit>) {
        val created = event.invoker
        (renderers as Map<K, R>).forEach { [key, renderer] -> created(key, renderer) }
    }
}
