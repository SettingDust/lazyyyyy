package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

/** A snapshot belongs to one table. Do not retain the mutable configuration list. */
class RendererExclusionSnapshot(ids: Iterable<*>?) {
    private val excluded = ids?.mapTo(HashSet()) { it.toString() }.orEmpty()

    fun <K> allows(key: K, id: (K) -> Any?): Boolean =
        excluded.isEmpty() || id(key)?.let { it.toString() !in excluded } != false
}

/** A missing override uses the normal factory. An explicit null task opts out. */
inline fun <P : Any, R : Any> prepareRendererTask(
    enabled: Boolean,
    custom: P?,
    prepare: (P) -> (() -> R)?,
    crossinline create: () -> R
): (() -> R)? = when {
    !enabled -> null
    custom != null -> prepare(custom)
    else -> ({ create() })
}
