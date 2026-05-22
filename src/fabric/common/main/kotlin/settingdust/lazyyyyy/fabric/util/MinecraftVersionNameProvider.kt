package settingdust.lazyyyyy.fabric.util

import net.fabricmc.loader.api.FabricLoader

class MinecraftVersionNameProvider : settingdust.lazyyyyy.util.MinecraftVersionNameProvider {
    override fun currentVersionName(): String = FabricLoader.getInstance()
        .getModContainer("minecraft")
        .orElseThrow()
        .metadata
        .version
        .friendlyString
}