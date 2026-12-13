package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import net.minecraft.world.entity.EntityType

object RendererQueue {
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
    @Suppress("UNCHECKED_CAST")
    fun ready(table: Map<*, *>, key: EntityType<*>): Boolean =
        table !is LazyRendererMap<*, *> ||
            (table as LazyRendererMap<EntityType<*>, *>).requestForRendering(key, scheduler)
}
