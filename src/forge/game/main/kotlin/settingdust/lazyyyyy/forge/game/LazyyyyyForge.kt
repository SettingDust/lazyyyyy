package settingdust.lazyyyyy.forge.game

import net.minecraftforge.fml.common.Mod
import settingdust.lazyyyyy.Lazyyyyy
import settingdust.lazyyyyy.game.lazy_entity_renderers.LazyEntityRenderers
import settingdust.lazyyyyy.game.lazy_entity_renderers.LazyRendererPlatform

@Mod(Lazyyyyy.ID)
object LazyyyyyForge {
    init {
        LazyEntityRenderers.bootstrap(LazyRendererPlatform.FORGE)
    }
}