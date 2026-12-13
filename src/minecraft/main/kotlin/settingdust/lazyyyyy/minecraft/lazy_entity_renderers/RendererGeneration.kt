package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.withLock

/** Construction and publication take separate leases. Waiting for an attempt holds neither. */
class RendererGeneration private constructor() {
    private val leases = ReentrantReadWriteLock()
    @Volatile var retired = false
        private set

    internal fun <R : Any> whileActive(action: () -> R): R? {
        val read = leases.readLock()
        // Never queue behind retirement: a constructor being drained may depend on this attempt.
        if (!read.tryLock()) return null
        try {
            return if (retired) null else action()
        } finally {
            read.unlock()
        }
    }

    companion object {
        @Volatile var current = RendererGeneration()
            private set

        @JvmStatic
        fun retire() {
            check(current.leases.readHoldCount == 0) { "Resource reload inside renderer construction or publication" }
            synchronized(this) {
                val old = current
                old.retired = true
                // Java constructors cannot be cancelled safely. Wait for active leases.
                old.leases.writeLock().withLock { current = RendererGeneration() }
            }
        }
    }
}
