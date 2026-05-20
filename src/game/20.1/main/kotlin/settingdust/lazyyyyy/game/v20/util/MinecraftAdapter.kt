package settingdust.lazyyyyy.game.v20.util

import net.minecraft.resources.ResourceLocation
import settingdust.lazyyyyy.game.util.Identifier
import settingdust.lazyyyyy.game.util.MinecraftAdapter


class MinecraftAdapter : MinecraftAdapter {
    override fun id(namespace: String, path: String): Identifier = ResourceLocation(namespace, path)
}