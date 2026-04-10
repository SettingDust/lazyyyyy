package settingdust.lazyyyyy.neoforge

import net.neoforged.fml.common.Mod
import settingdust.lazyyyyy.Lazyyyyy
import settingdust.lazyyyyy.game.lazy_entity_renderers.LazyEntityRenderers
import settingdust.lazyyyyy.game.lazy_entity_renderers.LazyRendererPlatform

@Mod(Lazyyyyy.ID)
object LazyyyyyNeoForge {
    init {
        LazyEntityRenderers.bootstrap(LazyRendererPlatform.NEOFORGE)
    }
}