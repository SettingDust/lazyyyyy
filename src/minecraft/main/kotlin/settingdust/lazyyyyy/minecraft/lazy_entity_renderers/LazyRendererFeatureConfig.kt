package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import settingdust.lazyyyyy.minecraft.LazyyyyyMixinConfig

object LazyRendererFeatureConfig {
    val enabled: Boolean
        get() = LazyyyyyMixinConfig.isFeatureEnabled(LazyyyyyMixinConfig.FEATURE_LAZY_ENTITY_RENDERERS)

    val entities: Boolean
        get() = enabled && LazyyyyyMixinConfig.isFeatureEnabled(LazyyyyyMixinConfig.FEATURE_LAZY_ENTITY_RENDERERS_ENTITIES)

    val blockEntities: Boolean
        get() = enabled && LazyyyyyMixinConfig.isFeatureEnabled(LazyyyyyMixinConfig.FEATURE_LAZY_ENTITY_RENDERERS_BLOCK_ENTITIES)

    val players: Boolean
        get() = enabled && LazyyyyyMixinConfig.isFeatureEnabled(LazyyyyyMixinConfig.FEATURE_LAZY_ENTITY_RENDERERS_PLAYERS)

    val strictCompat: Boolean
        get() = enabled && LazyyyyyMixinConfig.isFeatureEnabled(LazyyyyyMixinConfig.FEATURE_LAZY_ENTITY_RENDERERS_STRICT_COMPAT)
}
