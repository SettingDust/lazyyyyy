package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import settingdust.lazyyyyy.minecraft.util.Event

fun interface RendererTaskScheduler {
    /** Enqueue without blocking; return false when the bounded queue is full. */
    fun trySchedule(task: () -> Unit): Boolean
}

class LazyRendererMap<K : Any, R : Any> private constructor(
    private val category: String,
    private val slots: Map<K, Slot<R>>,
    private val warn: (String) -> Unit
) : AbstractMap<K, R>() {
    override val size get() = slots.size
    override fun containsKey(key: K) = slots.containsKey(key)
    override fun get(key: K): R? = slots[key]?.value

    /** Schedules only prepared, resource-independent work. False skips this draw.
     * Unknown keys keep the normal dispatcher path. */
    fun requestForRendering(key: K, scheduler: RendererTaskScheduler): Boolean = slots[key]?.request(scheduler) ?: true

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

    private class Slot<R : Any>(
        private var factory: (() -> R)?,
        private var background: (() -> R)?,
        private var notify: ((R) -> Unit)?
    ) {
        private val lock = ReentrantLock()
        private var pending: Creation<R>? = null
        @Volatile private var ready: R? = null
        private var creating: R? = null

        val value: R get() = ready ?: resolve()

        fun request(scheduler: RendererTaskScheduler): Boolean {
            if (ready != null) return true
            if (!lock.tryLock()) return false
            try {
                if (ready != null || creating != null) return true
                val task = pending
                if (task != null) {
                    val result = task.result.getNow(null) ?: return false
                    pending = null
                    publish(result.getOrThrow())
                    return true
                }
                if (factory == null) return false // Reentrant synchronous construction.
                val create = background ?: return true // Normal dispatcher lookup remains synchronous.
                val next = Creation(create)
                val requestingThread = Thread.currentThread()
                var scheduling = true
                var ranInline = false
                val accepted = scheduler.trySchedule {
                    if (Thread.currentThread() === requestingThread && scheduling) ranInline = true
                    else next.run()
                }
                scheduling = false
                if (accepted && !ranInline) pending = next
                return false
            } finally {
                lock.unlock()
            }
        }

        private fun resolve(): R {
            val task = lock.withLock {
                ready?.let { return it }
                creating?.let { return it } // Listener re-entry.
                pending ?: return createNow()
            }
            // Claim queued work, or wait outside the lock for a running factory, never for publication.
            task.run()
            val result = task.result.join()
            return lock.withLock {
                if (pending === task) {
                    pending = null
                    publish(result.getOrThrow())
                } else {
                    // A competing reader already consumed this same attempt.
                    result.getOrThrow()
                }
            }
        }

        private fun createNow(): R {
            val create = checkNotNull(factory) { "Recursive renderer construction" }
            factory = null
            val renderer = try {
                create()
            } catch (failure: Throwable) {
                factory = create
                throw failure
            }
            return publish(renderer)
        }

        private fun publish(renderer: R): R {
            factory = null
            background = null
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

    // A worker only completes this attempt. It cannot publish into a replaced map.
    private class Creation<R : Any>(private val create: () -> R) : Runnable {
        private val owner = AtomicReference<Thread>()
        val result = CompletableFuture<Result<R>>()

        override fun run() {
            val current = Thread.currentThread()
            if (owner.compareAndSet(null, current)) {
                result.complete(runCatching(create))
            } else {
                check(owner.get() !== current || result.isDone) { "Recursive renderer construction" }
            }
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
            category: String, providers: Map<K, P>, defer: (K) -> Boolean,
            event: Event<(K, R) -> Unit>, warn: (String) -> Unit, createRenderer: (P) -> R
        ): Map<K, R> = createWithAsync(category, providers, defer, event, warn, { null }, createRenderer)

        fun <K : Any, P, R : Any> createWithAsync(
            category: String,
            providers: Map<K, P>,
            defer: (K) -> Boolean,
            event: Event<(K, R) -> Unit>,
            warn: (String) -> Unit,
            prepare: (P) -> (() -> R)?,
            createRenderer: (P) -> R
        ): Map<K, R> {
            val slots = LinkedHashMap<K, Slot<R>>(providers.size)
            providers.forEach { [key, provider] ->
                val lazy = defer(key)
                val slot = Slot({ createRenderer(provider) }, if (lazy) prepare(provider) else null) {
                    event.invoker(key, it)
                }
                slots[key] = slot
                if (!lazy) slot.value
            }
            return LazyRendererMap(category, slots, warn)
        }
    }
}
