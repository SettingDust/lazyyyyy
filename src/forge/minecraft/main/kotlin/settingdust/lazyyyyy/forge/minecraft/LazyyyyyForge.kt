package settingdust.lazyyyyy.forge.minecraft

import net.minecraftforge.fml.common.Mod
import settingdust.lazyyyyy.Lazyyyyy
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyEntityRenderers
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererPlatform

@Mod(Lazyyyyy.ID)
object LazyyyyyForge {
    init {
        LazyEntityRenderers.bootstrap(LazyRendererPlatform.FORGE)
    }
}