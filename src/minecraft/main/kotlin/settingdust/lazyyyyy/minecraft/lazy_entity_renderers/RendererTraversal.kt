package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import java.util.concurrent.ConcurrentHashMap

internal object RendererTraversal {
    private data class Site(val category: String, val caller: StackTraceElement)

    private val reported = ConcurrentHashMap.newKeySet<Site>()
    private val walker = StackWalker.getInstance()

    fun warnOnce(category: String, warn: (String) -> Unit) {
        val caller = walker.walk { frames ->
            frames.filter { frame ->
                val name = frame.className
                !name.startsWith(RendererTraversal::class.java.name) &&
                    !name.startsWith(RendererMapView::class.java.name) &&
                    !name.startsWith("kotlin.") && !name.startsWith("java.util.")
            }.findFirst().orElse(null)?.toStackTraceElement()
        } ?: return
        if (reported.add(Site(category, caller))) warn("Renderer map traversal: $category at $caller")
    }
}
