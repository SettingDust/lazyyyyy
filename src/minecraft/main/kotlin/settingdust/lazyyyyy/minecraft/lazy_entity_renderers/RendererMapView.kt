package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

/** Read-only renderer table. Iterating keys or retaining an entry never resolves its value. */
abstract class RendererMapView<K : Any, R : Any>(
    private val category: String,
    private val warn: (String) -> Unit
) : AbstractMap<K, R>() {
    abstract override val size: Int
    abstract override fun containsKey(key: K): Boolean
    abstract override fun get(key: K): R?
    protected abstract fun keyIterator(): Iterator<K>

    final override val entries: Set<Map.Entry<K, R>> = object : AbstractSet<Map.Entry<K, R>>() {
        override val size get() = this@RendererMapView.size

        override fun iterator(): Iterator<Map.Entry<K, R>> {
            RendererTraversal.warnOnce(category, warn)
            val keys = keyIterator()
            return object : Iterator<Map.Entry<K, R>> {
                override fun hasNext() = keys.hasNext()
                override fun next() = RendererEntry(keys.next())
            }
        }
    }

    private inner class RendererEntry(override val key: K) : Map.Entry<K, R> {
        override val value get() = checkNotNull(this@RendererMapView[key])
        override fun equals(other: Any?) = other is Map.Entry<*, *> && key == other.key && value == other.value
        override fun hashCode() = key.hashCode() xor value.hashCode()
        override fun toString() = "$key=$value"
    }
}
