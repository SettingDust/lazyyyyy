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
class RendererPlugin20 : RendererPlugin()

abstract class ModernFixPlugin : RendererPlugin() {
    override fun shouldApplyMixin(targetClassName: String, mixinClassName: String): Boolean =
        asyncEnabled && LoaderAdapter.getInstance().isModLoaded("modernfix") &&
            super.shouldApplyMixin(targetClassName, mixinClassName)
}

// NeoForge may also discover the Forge manifest in the plugin layer.
@RequiresMinecraft(MinecraftVersion.V1_20_1)
class ModernFixPlugin20 : ModernFixPlugin()

@RequiresMinecraft(MinecraftVersion.V1_21, MinecraftVersion.V26_1)
class ModernFixPluginNeoForge : ModernFixPlugin()

@RequiresMinecraft(MinecraftVersion.V1_21)
class RendererPlugin21 : RendererPlugin()

@RequiresMinecraft(MinecraftVersion.V26_1, MinecraftVersion.V26_2, MinecraftVersion.V26_4)
class RendererPlugin26 : RendererPlugin()
