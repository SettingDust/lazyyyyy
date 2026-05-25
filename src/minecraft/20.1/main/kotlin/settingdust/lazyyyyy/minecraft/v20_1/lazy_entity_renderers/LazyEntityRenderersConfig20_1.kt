package settingdust.lazyyyyy.minecraft.v20_1.lazy_entity_renderers

import me.fzzyhmstrs.fzzy_config.annotations.Comment
import me.fzzyhmstrs.fzzy_config.annotations.NonSync
import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier
import net.minecraft.resources.ResourceLocation
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyEntityRenderersConfig

class LazyEntityRenderersConfig20_1 : Config(LazyEntityRenderersConfig.ID as ResourceLocation),
    LazyEntityRenderersConfig {

    @NonSync
    @Comment("Entity type IDs to skip lazy loading (force eager creation). Format: namespace:path, e.g. minecraft:zombie")
    override var excludedEntityTypes: Iterable<*> = ValidatedIdentifier().toList()

    @NonSync
    @Comment("Block entity type IDs to skip lazy loading. Format: namespace:path, e.g. minecraft:chest")
    override var excludedBlockEntityTypes: Iterable<*> = ValidatedIdentifier().toList()

    override fun fileType() = FileType.JSON5
}