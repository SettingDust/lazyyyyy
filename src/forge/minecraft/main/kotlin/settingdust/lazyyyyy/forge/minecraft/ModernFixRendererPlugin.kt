package settingdust.lazyyyyy.forge.minecraft

import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererPlugin
import settingdust.lazyyyyy.bootstrap.util.LoaderAdapter

class ModernFixRendererPlugin : RendererPlugin() {
    override fun shouldApplyMixin(targetClassName: String, mixinClassName: String): Boolean =
        super.shouldApplyMixin(targetClassName, mixinClassName) &&
            LoaderAdapter.getInstance().isModLoaded("modernfix") && asyncEnabled
}
