package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

/** Assemble in provider order, preparing background work only for deferred entries. */
internal fun <K : Any, P, R : Any> rendererSlots(
    providers: Map<K, P>,
    defer: (K) -> Boolean,
    prepare: (P) -> (() -> R)?,
    createRenderer: (P) -> R,
    generation: RendererGeneration?,
    onCreated: (K, R) -> Unit
): Map<K, RendererSlot<R>> {
    val slots = LinkedHashMap<K, RendererSlot<R>>(providers.size)
    providers.forEach { [key, provider] ->
        val lazy = defer(key)
        val task = if (lazy) prepare(provider) else null
        val create = { createRenderer(provider) }
        val slot = RendererSlot(
            create,
            task,
            generation
        ) {
            onCreated(key, it)
        }
        slots[key] = slot
        if (!lazy) slot.value
    }
    return slots
}
