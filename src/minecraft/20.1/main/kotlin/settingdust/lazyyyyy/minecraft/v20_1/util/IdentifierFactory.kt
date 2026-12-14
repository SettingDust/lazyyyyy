package settingdust.lazyyyyy.minecraft.v20_1.util

import net.minecraft.resources.ResourceLocation
import settingdust.lazyyyyy.bootstrap.util.CommonIdentifier
import settingdust.lazyyyyy.bootstrap.util.IdentifierFactory as IdentifierFactoryService
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

class IdentifierFactory : IdentifierFactoryService {
    init {
        MinecraftVersion.V1_20_1.requireCurrent()
    }

    @Suppress("USELESS_CAST")
    override fun create(namespace: String, path: String): CommonIdentifier =
        ResourceLocation(namespace, path) as CommonIdentifier

    @Suppress("USELESS_CAST")
    override fun parse(value: String): CommonIdentifier =
        ResourceLocation(value) as CommonIdentifier
}