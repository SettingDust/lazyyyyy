package settingdust.lazyyyyy.game

import me.fzzyhmstrs.fzzy_config.annotations.Comment
import me.fzzyhmstrs.fzzy_config.annotations.NonSync
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier
import net.minecraft.resources.ResourceLocation
import settingdust.lazyyyyy.Lazyyyyy

@NonSync
class LazyyyyyConfig : Config(ResourceLocation(Lazyyyyy.ID, "lazy_entity_renderers")) {
    companion object {
        val instance = ConfigApi.registerAndLoadConfig(::LazyyyyyConfig)
    }

    @Comment("Entity type IDs to skip lazy loading (force eager creation). Format: namespace:path, e.g. minecraft:zombie")
    var excludedEntityTypes = ValidatedIdentifier().toList()

    @Comment("Block entity type IDs to skip lazy loading. Format: namespace:path, e.g. minecraft:chest")
    var excludedBlockEntityTypes = ValidatedIdentifier().toList()

    override fun fileType() = FileType.JSON5
}
