package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

/** For native factories that return all renderers together. Keys are known before the first lookup. */
class BatchRendererMap<K : Any, R : Any>(
    category: String,
    keys: Set<K>,
    warn: (String) -> Unit,
    create: () -> Map<K, R>,
    onCreated: (Map<K, R>) -> Unit
) : RendererMapView<K, R>(category, warn) {
    private val knownKeys = keys.toSet()
    // A per-key slot here would block a listener reentering the table during publication.
    private val table = RendererSlot(create, null, onCreated = onCreated)

    override val size get() = knownKeys.size
    override fun containsKey(key: K) = key in knownKeys
    override fun keyIterator() = knownKeys.iterator()

    override fun get(key: K): R? {
        if (key !in knownKeys) return null
        return checkNotNull(table.value[key]) { "No renderer registered for $key" }
    }
}
