package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import java.util.IdentityHashMap
import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

internal class RendererSlot<R : Any>(
    private var factory: (() -> R)?,
    private var background: (() -> R)?,
    private val generation: RendererGeneration? = null,
    private var onCreated: ((R) -> Unit)?
) {
    private val lock = ReentrantLock()
    private var pending: Attempt<R>? = null
    @Volatile private var ready: R? = null

    val value: R get() = ready ?: resolve()

    private fun <T : Any> whileActive(action: () -> T): T? =
        if (generation == null) action() else generation.whileActive(action)

    private fun resolve(): R {
        val attempt = lock.withLock {
            ready?.let { return it }
            pending ?: Attempt(checkNotNull(factory)).also { pending = it }
        }
        // Claim queued work or wait for its owner without holding the slot lock.
        // Retirement stops workers. A direct lookup still owns the synchronous contract.
        if (generation == null || generation.whileActive { attempt.run() } == null) attempt.run()
        val result = attempt.awaitResult()
        val publication = lock.withLock {
            if (pending !== attempt) return result.getOrThrow()
            publish(result)
        }
        whileActive { publication.notifyListener() }
        return publication.renderer
    }

    fun request(scheduler: RendererTaskScheduler): Boolean {
        if (ready != null) return true
        return whileActive {
            if (!lock.tryLock()) return@whileActive false
            val publication = try {
                if (ready != null) return@whileActive true
                val attempt = pending
                if (attempt == null) {
                    val next = Attempt(background ?: return@whileActive true)
                    // Check before claiming so a skipped task remains available to synchronous callers.
                    if (scheduler.enqueue { whileActive { next.run(worker = true) } }) pending = next
                    return@whileActive false
                }
                publish(attempt.result.getNow(null) ?: return@whileActive false)
            } finally {
                lock.unlock()
            }
            publication.notifyListener()
            true
        } ?: false
    }

    // Only the first consumer detaches the listener. A failed attempt leaves both factories available.
    private fun publish(result: Result<R>): Publication<R> {
        pending = null
        val renderer = result.getOrThrow()
        val publication = Publication(renderer, checkNotNull(onCreated))
        factory = null
        background = null
        onCreated = null
        ready = renderer
        return publication
    }

    private class Publication<R>(val renderer: R, val listener: (R) -> Unit) {
        fun notifyListener() = listener(renderer)
    }

    private class Attempt<R : Any>(private val create: () -> R) {
        private val owner = AtomicReference<Thread>()
        val result = CompletableFuture<Result<R>>()

        fun run(worker: Boolean = false) {
            val current = Thread.currentThread()
            if (owner.compareAndSet(null, current)) {
                result.complete(runCatching { RendererConstruction.run(worker, create) })
            } else check(owner.get() !== current || result.isDone) { "Recursive renderer construction" }
        }

        fun awaitResult(): Result<R> {
            if (result.isDone) return result.join()
            val current = Thread.currentThread()
            synchronized(waiting) {
                // run() already claimed an owner. A finished attempt no longer blocks its
                // waiter, even if that thread has not yet removed its edge in finally.
                var next: Attempt<*>? = this
                while (next != null && !next.result.isDone) {
                    val thread = next.owner.get()
                    check(thread !== current) { "Cyclic renderer construction across threads" }
                    next = waiting[thread]
                }
                waiting[current] = this
            }
            try {
                return result.join()
            } finally {
                synchronized(waiting) { waiting.remove(current) }
            }
        }

        private companion object {
            // Shared across tables. Never hold this monitor during construction or join.
            val waiting = IdentityHashMap<Thread, Attempt<*>>()
        }
    }
}

// Caller-runs executors must never turn a draw request into synchronous construction.
private fun RendererTaskScheduler.enqueue(task: () -> Unit): Boolean {
    val caller = Thread.currentThread()
    var submitting = true
    var inline = false
    val accepted = trySchedule {
        if (Thread.currentThread() === caller && submitting) inline = true else task()
    }
    submitting = false
    return accepted && !inline
}
