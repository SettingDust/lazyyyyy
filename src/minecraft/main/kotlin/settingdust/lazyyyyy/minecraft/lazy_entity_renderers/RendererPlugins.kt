package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import settingdust.lazyyyyy.minecraft.LazyyyyyMixinConfig
import settingdust.lazyyyyy.minecraft.LazyyyyyMixinPlugin
import settingdust.lazyyyyy.minecraft.RequiresMinecraft
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

abstract class RendererPlugin : LazyyyyyMixinPlugin() {
    override fun shouldApplyMixin(targetClassName: String, mixinClassName: String): Boolean {
        if (!super.shouldApplyMixin(targetClassName, mixinClassName)) return false
        if (!mixinClassName.contains(".lazy_entity_renderers.async.")) return true
        return asyncEnabled
    }

    companion object {
        val asyncEnabled by lazy {
            LazyRendererFeatureConfig.entities &&
                LazyyyyyMixinConfig.shouldApplyFeature("lazy_entity_renderers.async")
        }
    }
}

@RequiresMinecraft(MinecraftVersion.V1_20_1)
class RendererPlugin20 : RendererPlugin()

@RequiresMinecraft(MinecraftVersion.V1_21)
class RendererPlugin21 : RendererPlugin()

@RequiresMinecraft(MinecraftVersion.V26)
class RendererPlugin26 : RendererPlugin()
