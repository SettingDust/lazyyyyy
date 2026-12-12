package settingdust.lazyyyyy.forge.minecraft

import dev.nyon.klf.MOD_BUS
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
import settingdust.lazyyyyy.minecraft.config.registerFeatureConfigUiIfAvailable
import net.minecraftforge.fml.common.Mod
import settingdust.lazyyyyy.Lazyyyyy
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyEntityRenderers
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererPlatform

@Mod(Lazyyyyy.ID)
object LazyyyyyForge {
    init {
        MOD_BUS.addListener<FMLClientSetupEvent> { event -> event.enqueueWork { registerFeatureConfigUiIfAvailable() } }
        LazyEntityRenderers.bootstrap(LazyRendererPlatform.FORGE)
    }
}