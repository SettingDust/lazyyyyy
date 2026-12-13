package settingdust.lazyyyyy.minecraft.v21_1.lazy_entity_renderers
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.world.entity.EntityType
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererMap
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererTaskScheduler

/** Optional override for lazy providers. Return null to force synchronous creation.
 * The task must produce the same renderer as create, tolerate synchronous takeover and retry,
 * and remain safe after reload without live resources, GPU access or main-thread callbacks. */
interface AsyncRendererProvider {
    fun prepareRenderer(context: EntityRendererProvider.Context): (() -> EntityRendererValue)?
}

object AsyncRenderers {
    private val workerScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val tasks = Channel<() -> Unit>(capacity = 32)
    private val scheduler = RendererTaskScheduler { task ->
        if (tasks.trySend(task).isFailure) return@RendererTaskScheduler false
        workerScope.launch(CoroutineName("Lazyyyyy entity renderer")) {
            tasks.receive().invoke()
        }
        true
    }

    @JvmStatic
    fun prepare(provider: EntityRendererProvider<*>, context: EntityRendererProvider.Context) =
        if (provider is AsyncRendererProvider) provider.prepareRenderer(context)
        else ({ provider.create(context) })

    @JvmStatic
    @Suppress("UNCHECKED_CAST")
    fun ready(table: Map<*, *>, key: EntityType<*>): Boolean =
        table !is LazyRendererMap<*, *> ||
            (table as LazyRendererMap<EntityType<*>, *>).requestForRendering(key, scheduler)
}
