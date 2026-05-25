package settingdust.lazyyyyy.minecraft

import me.fzzyhmstrs.fzzy_config.annotations.Comment
import me.fzzyhmstrs.fzzy_config.annotations.NonSync
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier
import settingdust.lazyyyyy.Lazyyyyy

class LazyEntityRenderersConfig26_1 : Config(Lazyyyyy.id("lazy_entity_renderers")), LazyEntityRenderersConfig {

    @NonSync
    @Comment("Entity type IDs to skip lazy loading (force eager creation). Format: namespace:path, e.g. minecraft:zombie")
    override var excludedEntityTypes: Iterable<*> = ValidatedIdentifier().toList()

    @NonSync
    @Comment("Block entity type IDs to skip lazy loading. Format: namespace:path, e.g. minecraft:chest")
    override var excludedBlockEntityTypes: Iterable<*> = ValidatedIdentifier().toList()

    override fun fileType() = FileType.JSON5

    companion object {
        val instance = ConfigApi.registerAndLoadConfig(::LazyEntityRenderersConfig26_1)
    }
}
