package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.entity.BlockEntityType
import settingdust.lazyyyyy.minecraft.LazyyyyyConfig
import settingdust.lazyyyyy.util.LoaderAdapter

enum class RendererLoadMode {
    EAGER,
    LAZY_ON_DEMAND,
    DISABLED
}

object RendererCompatPolicy {
    private val playerConflicts = setOf(
        "botania",
        "curios",
        "entity_model_features",
        "emf",
        "iris",
        "oculus",
        "tenshilib"
    )

    private val blockEntityConflictNamespaces = setOf(
        "spectrum",
        "joy_of_painting",
        "habitat",
        "rubinated_nether"
    )

    fun entityMode(): RendererLoadMode {
        if (!LazyRendererFeatureConfig.entities) return RendererLoadMode.DISABLED
        return RendererLoadMode.LAZY_ON_DEMAND
    }

    fun blockEntityMode(): RendererLoadMode {
        if (!LazyRendererFeatureConfig.blockEntities) return RendererLoadMode.DISABLED
        return RendererLoadMode.LAZY_ON_DEMAND
    }

    fun playerMode(): RendererLoadMode {
        if (!LazyRendererFeatureConfig.players) return RendererLoadMode.DISABLED
        return if (LazyRendererFeatureConfig.strictCompat || hasAny(playerConflicts)) {
            RendererLoadMode.EAGER
        } else {
            RendererLoadMode.LAZY_ON_DEMAND
        }
    }

    fun shouldUseLazyForEntity() = entityMode() == RendererLoadMode.LAZY_ON_DEMAND

    fun shouldUseLazyForEntityType(type: EntityType<*>): Boolean {
        if (!shouldUseLazyForEntity()) return false
        val key = BuiltInRegistries.ENTITY_TYPE.getKey(type) ?: return false
        val keyStr = key.toString()
        return excludedIds("excludedEntityTypes").none { it.toString() == keyStr }
    }

    fun shouldUseLazyForBlockEntity() = blockEntityMode() == RendererLoadMode.LAZY_ON_DEMAND

    fun shouldUseLazyForBlockEntityType(type: BlockEntityType<*>): Boolean {
        if (!shouldUseLazyForBlockEntity()) return false
        val key = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type) ?: return false
        val keyStr = key.toString()
        if (keyStr.contains("skull") || keyStr.contains("sign") || keyStr.contains("chest")) return false
        if (keyStr.substringBefore(':') in blockEntityConflictNamespaces) return false
        return excludedIds("excludedBlockEntityTypes").none { it.toString() == keyStr }
    }

    fun shouldUseLazyForPlayer() = playerMode() == RendererLoadMode.LAZY_ON_DEMAND

    private fun hasAny(modIds: Set<String>): Boolean = modIds.any(::isModLoaded)

    private fun excludedIds(fieldName: String): Iterable<*> = runCatching {
        LazyyyyyConfig.instance.javaClass.getDeclaredField(fieldName).let { field ->
            field.isAccessible = true
            field.get(LazyyyyyConfig.instance) as? Iterable<*>
        }
    }.getOrNull() ?: emptyList<Any>()

    private fun isModLoaded(modId: String): Boolean = runCatching {
        LoaderAdapter.getInstance().isModLoaded(modId)
    }.getOrDefault(false)
}
