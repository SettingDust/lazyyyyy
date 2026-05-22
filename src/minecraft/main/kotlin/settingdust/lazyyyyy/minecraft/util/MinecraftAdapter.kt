package settingdust.lazyyyyy.minecraft.util

import settingdust.lazyyyyy.util.ServiceLoaderUtil

interface MinecraftAdapter {
    companion object : MinecraftAdapter by ServiceLoaderUtil.findService(MinecraftAdapter::class.java)

    fun id(namespace: String, path: String): Identifier
}