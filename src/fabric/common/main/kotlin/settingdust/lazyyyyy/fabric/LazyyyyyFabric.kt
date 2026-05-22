package settingdust.lazyyyyy.fabric

import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyEntityRenderers
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererPlatform

object LazyyyyyFabric {
    @JvmStatic
    fun init() {
    }

    @JvmStatic
    fun clientInit() {
        LazyEntityRenderers.bootstrap(LazyRendererPlatform.FABRIC)
    }
}

object LazyyyyyFabricClient {
    @JvmStatic
    fun init() {
        LazyyyyyFabric.clientInit()
    }
}