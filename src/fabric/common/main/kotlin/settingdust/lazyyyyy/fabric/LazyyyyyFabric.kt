package settingdust.lazyyyyy.fabric

import settingdust.lazyyyyy.minecraft.config.registerFeatureConfigUiIfAvailable

object LazyyyyyFabric {
    @JvmStatic
    fun init() {
    }

    @JvmStatic
    fun clientInit() {
        registerFeatureConfigUiIfAvailable()
    }
}

object LazyyyyyFabricClient {
    @JvmStatic
    fun init() {
        LazyyyyyFabric.clientInit()
    }
}