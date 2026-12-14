package settingdust.lazyyyyy.minecraft.v20_1.config

import me.fzzyhmstrs.fzzy_config.annotations.Comment
import me.fzzyhmstrs.fzzy_config.annotations.NonSync
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.config.ConfigAction
import net.minecraft.network.chat.Component
import net.minecraft.client.resources.language.I18n
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum
import net.minecraft.resources.ResourceLocation
import settingdust.lazyyyyy.bootstrap.Lazyyyyy
import settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig
import settingdust.lazyyyyy.minecraft.config.FeatureConfigUi
import settingdust.lazyyyyy.minecraft.config.FeatureConfigUiFactory
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

class FeatureConfigUiFactory20_1 : FeatureConfigUiFactory {
    init { MinecraftVersion.V1_20_1.requireCurrent() }
    override fun create(): Config = EarlyFeatures()
    override fun translate(key: String, vararg args: Any): String = I18n.get(key, *args)
}

class EarlyFeatures : Config(ResourceLocation(Lazyyyyy.ID, "early_features")) {
    @NonSync
    @Comment("Restart Minecraft for changes to take effect.")
    var faster_mixin = ValidatedEnum(FeatureConfigUi.value(LazyyyyyEarlyConfig.FASTER_MIXIN))

    @NonSync
    @Comment("Search other JARs for missing refmaps. Restart required.")
    var refmap_global_search = ValidatedEnum(FeatureConfigUi.value(LazyyyyyEarlyConfig.FASTER_MIXIN_REFMAP_GLOBAL_SEARCH))

    @NonSync
    @Comment("Accelerate module resolution. Restart required.")
    var faster_module_resolver = ValidatedEnum(FeatureConfigUi.value(LazyyyyyEarlyConfig.FASTER_MODULE_RESOLVER))

    @NonSync
    @Comment("Allocate Forge event listener lists on demand. Restart required.")
    var lazy_event_listener_lists = ValidatedEnum(FeatureConfigUi.value(LazyyyyyEarlyConfig.LAZY_EVENT_LISTENER_LISTS))

    @NonSync
    var retry_save = ConfigAction.Builder().title(Component.translatable("lazyyyyy.early_features.retry_save.button"))
        .build(Runnable { FeatureConfigUi.retry() })

    override fun onUpdateClient() = saveChanges()

    private fun saveChanges() {
        FeatureConfigUi.save(mapOf(
            LazyyyyyEarlyConfig.FASTER_MIXIN to faster_mixin.get(),
            LazyyyyyEarlyConfig.FASTER_MIXIN_REFMAP_GLOBAL_SEARCH to refmap_global_search.get(),
            LazyyyyyEarlyConfig.FASTER_MODULE_RESOLVER to faster_module_resolver.get(),
            LazyyyyyEarlyConfig.LAZY_EVENT_LISTENER_LISTS to lazy_event_listener_lists.get(),
        ))
    }
}
