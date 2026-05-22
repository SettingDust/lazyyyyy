@file:Suppress(
    "ARGUMENT_TYPE_MISMATCH",
    "MISSING_DEPENDENCY_CLASS",
    "MISSING_DEPENDENCY_SUPERCLASS_IN_TYPE_ARGUMENT"
)

package settingdust.lazyyyyy.minecraft

import me.fzzyhmstrs.fzzy_config.annotations.Comment
import me.fzzyhmstrs.fzzy_config.annotations.NonSync
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier
import net.minecraft.resources.ResourceLocation
import settingdust.lazyyyyy.Lazyyyyy

class LazyyyyyConfig : Config(Lazyyyyy.id("lazy_entity_renderers") as ResourceLocation) {
    companion object {
        val instance = ConfigApi.registerAndLoadConfig(::LazyyyyyConfig)
    }

    @NonSync
    @Comment("Entity type IDs to skip lazy loading (force eager creation). Format: namespace:path, e.g. minecraft:zombie")
    var excludedEntityTypes = ValidatedIdentifier().toList()

    @NonSync
    @Comment("Block entity type IDs to skip lazy loading. Format: namespace:path, e.g. minecraft:chest")
    var excludedBlockEntityTypes = ValidatedIdentifier().toList()

    override fun fileType() = FileType.JSON5
}
