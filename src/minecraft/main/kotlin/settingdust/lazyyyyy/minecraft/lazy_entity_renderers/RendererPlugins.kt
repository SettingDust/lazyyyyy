package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import settingdust.lazyyyyy.minecraft.LazyyyyyMixinConfig
import settingdust.lazyyyyy.minecraft.LazyyyyyMixinPlugin
import settingdust.lazyyyyy.minecraft.RequiresMinecraft
import settingdust.lazyyyyy.bootstrap.util.LoaderAdapter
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
class RendererPlugin20 : RendererPlugin() {
    override fun shouldApplyMixin(targetClassName: String, mixinClassName: String): Boolean {
        // Newer NeoForge also discovers the nested Forge manifest in its plugin layer.
        if (!super.shouldApplyMixin(targetClassName, mixinClassName)) return false
        return mixinPackage != "settingdust.lazyyyyy.forge.minecraft.mixin.compat.modernfix" ||
            (LoaderAdapter.getInstance().isModLoaded("modernfix") && asyncEnabled)
    }
}

@RequiresMinecraft(MinecraftVersion.V1_21)
class RendererPlugin21 : RendererPlugin()

@RequiresMinecraft(MinecraftVersion.V26_1, MinecraftVersion.V26_2, MinecraftVersion.V26_4)
class RendererPlugin26 : RendererPlugin()
