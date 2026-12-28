package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import settingdust.lazyyyyy.minecraft.util.Event

fun interface RendererTaskScheduler {
    /** Enqueue without blocking; return false when the bounded queue is full. */
    fun trySchedule(task: () -> Unit): Boolean
}

class LazyRendererMap<K : Any, R : Any> private constructor(
    category: String,
    private val slots: Map<K, RendererSlot<R>>,
    private val generation: RendererGeneration,
    warn: (String) -> Unit
) : RendererMapView<K, R>(category, warn) {
    override val size get() = slots.size
    override fun containsKey(key: K) = slots.containsKey(key)
    override fun get(key: K): R? = slots[key]?.value
    override fun keyIterator() = slots.keys.iterator()

    /** Schedules only prepared, resource-independent work. False skips this draw.
     * Unknown keys keep the normal dispatcher path. */
    fun requestForRendering(key: K, scheduler: RendererTaskScheduler): Boolean {
        val slot = slots[key] ?: return true
        return !generation.retired && slot.request(scheduler)
    }

    companion object {
        fun <K : Any, P, R : Any> create(
            category: String, providers: Map<K, P>, defer: (K) -> Boolean,
            event: Event<(K, R) -> Unit>, warn: (String) -> Unit, createRenderer: (P) -> R
        ): Map<K, R> = assemble(category, providers, defer, event, warn, { null }, createRenderer, RendererGeneration.current)

        fun <K : Any, P, R : Any> createWithAsync(
            category: String,
            providers: Map<K, P>,
            defer: (K) -> Boolean,
            event: Event<(K, R) -> Unit>,
            warn: (String) -> Unit,
            prepare: (P) -> (() -> R)?,
            createRenderer: (P) -> R
        ): Map<K, R> = assemble(category, providers, defer, event, warn, prepare, createRenderer, RendererGeneration.current)

        private fun <K : Any, P, R : Any> assemble(
            category: String, providers: Map<K, P>, defer: (K) -> Boolean,
            event: Event<(K, R) -> Unit>, warn: (String) -> Unit,
            prepare: (P) -> (() -> R)?, createRenderer: (P) -> R,
            generation: RendererGeneration
        ): Map<K, R> {
            val slots = rendererSlots(providers, defer, prepare, createRenderer, generation) { key, renderer ->
                event.invoker(key, renderer)
            }
            return LazyRendererMap(category, slots, generation, warn)
        }
    }
}
