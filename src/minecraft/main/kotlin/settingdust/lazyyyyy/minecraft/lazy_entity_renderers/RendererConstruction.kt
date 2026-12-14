package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

/** Only the worker that won the attempt may initialize its own unpublished renderer. */
object RendererConstruction {
    private class Scope { var renderer: Any? = null }
    private val current = ThreadLocal<Scope>()

    internal fun <R> run(worker: Boolean, create: () -> R): R {
        val outer = current.get()
        if (!worker && outer == null) return create()
        // A nested synchronous lookup must not borrow the outer task’s permission.
        if (worker) current.set(Scope()) else current.remove()
        try {
            return create()
        } finally {
            if (outer == null) current.remove() else current.set(outer)
        }
    }

    @JvmStatic
    fun constructed(renderer: Any) {
        val scope = current.get() ?: return
        if (scope.renderer == null) scope.renderer = renderer
    }

    @JvmStatic
    fun owns(renderer: Any): Boolean = current.get()?.renderer === renderer
}
