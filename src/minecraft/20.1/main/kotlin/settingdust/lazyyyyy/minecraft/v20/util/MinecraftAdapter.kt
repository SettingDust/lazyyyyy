package settingdust.lazyyyyy.minecraft.v20.util

import net.minecraft.resources.ResourceLocation
import settingdust.lazyyyyy.minecraft.util.Identifier
import settingdust.lazyyyyy.minecraft.util.MinecraftAdapter


class MinecraftAdapter : MinecraftAdapter {
    override fun id(namespace: String, path: String): Identifier = ResourceLocation(namespace, path)
}