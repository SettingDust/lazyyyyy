package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import java.util.concurrent.ConcurrentHashMap
import settingdust.lazyyyyy.minecraft.util.Event

class LazyRendererMap<K : Any, R : Any> private constructor(
    private val category: String,
    private val slots: Map<K, Slot<R>>,
    private val warn: (String) -> Unit
) : AbstractMap<K, R>() {
    override val size get() = slots.size
    override fun containsKey(key: K) = slots.containsKey(key)
    override fun get(key: K): R? = slots[key]?.value

    override val entries: Set<Map.Entry<K, R>> = object : AbstractSet<Map.Entry<K, R>>() {
        override val size get() = slots.size

        override fun iterator(): Iterator<Map.Entry<K, R>> {
            warnOnce()
            val iterator = slots.iterator()
            return object : Iterator<Map.Entry<K, R>> {
                override fun hasNext() = iterator.hasNext()
                override fun next() = RendererEntry(iterator.next())
            }
        }
    }

    // Reading an entry key (including keySet iteration) must not force the value.
    private class RendererEntry<K, R : Any>(private val slot: Map.Entry<K, Slot<R>>) : Map.Entry<K, R> {
        override val key get() = slot.key
        override val value get() = slot.value.value
        override fun equals(other: Any?) = other is Map.Entry<*, *> && key == other.key && value == other.value
        override fun hashCode() = key.hashCode() xor value.hashCode()
        override fun toString() = "$key=$value"
    }

    private class Slot<R : Any>(private var factory: (() -> R)?, private var notify: ((R) -> Unit)?) {
        @Volatile private var ready: R? = null
        private var creating: R? = null

        val value: R get() = ready ?: resolve()

        @Synchronized
        private fun resolve(): R {
            ready?.let { return it }
            // A creation listener may look up this same renderer.
            creating?.let { return it }
            val create = checkNotNull(factory) { "Recursive renderer construction" }
            factory = null
            val renderer = try {
                create()
            } catch (failure: Throwable) {
                factory = create
                throw failure
            }
            creating = renderer
            try {
                notify?.invoke(renderer)
            } finally {
                notify = null
                creating = null
                ready = renderer
            }
            return renderer
        }
    }

    private fun warnOnce() {
        val caller = Throwable().stackTrace.firstOrNull {
            !it.className.startsWith(LazyRendererMap::class.java.name) &&
                !it.className.startsWith("kotlin.") && !it.className.startsWith("java.util.")
        } ?: return
        val source = "$category at $caller"
        if (reported.add(source)) warn("Renderer map traversal: $source")
    }

    companion object {
        private val reported = ConcurrentHashMap.newKeySet<String>()

        fun <K : Any, P, R : Any> create(
            category: String,
            providers: Map<K, P>,
            defer: (K) -> Boolean,
            event: Event<(K, R) -> Unit>,
            warn: (String) -> Unit,
            createRenderer: (P) -> R
        ): Map<K, R> {
            val slots = LinkedHashMap<K, Slot<R>>(providers.size)
            providers.forEach { [key, provider] ->
                val slot = Slot({ createRenderer(provider) }) { event.invoker(key, it) }
                slots[key] = slot
                if (!defer(key)) slot.value
            }
            return LazyRendererMap(category, slots, warn)
        }
    }
}
