package settingdust.lazyyyyy.game.lazy_entity_renderers

import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.entity.BlockEntityType
import settingdust.lazyyyyy.game.LazyyyyyConfig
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
        val key = EntityType.getKey(type) ?: return false
        return LazyyyyyConfig.instance.excludedEntityTypes.none { it == key }
    }

    fun shouldUseLazyForBlockEntity() = blockEntityMode() == RendererLoadMode.LAZY_ON_DEMAND

    fun shouldUseLazyForBlockEntityType(type: BlockEntityType<*>): Boolean {
        if (!shouldUseLazyForBlockEntity()) return false
        val key = BlockEntityType.getKey(type) ?: return false
        val keyStr = key.toString()
        if (keyStr.contains("skull") || keyStr.contains("sign") || keyStr.contains("chest")) return false
        if (key.namespace in blockEntityConflictNamespaces) return false
        return LazyyyyyConfig.instance.excludedBlockEntityTypes.none { it == key }
    }

    fun shouldUseLazyForPlayer() = playerMode() == RendererLoadMode.LAZY_ON_DEMAND

    private fun hasAny(modIds: Set<String>): Boolean = modIds.any(::isModLoaded)

    private fun isModLoaded(modId: String): Boolean = runCatching {
        LoaderAdapter.get().isModLoaded(modId)
    }.getOrDefault(false)
}
