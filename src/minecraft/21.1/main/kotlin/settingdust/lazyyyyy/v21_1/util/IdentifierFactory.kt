package settingdust.lazyyyyy.v21_1.util

import net.minecraft.resources.ResourceLocation
import settingdust.lazyyyyy.util.CommonIdentifier
import settingdust.lazyyyyy.util.IdentifierFactory
import settingdust.lazyyyyy.util.MinecraftVersion

class IdentifierFactory : IdentifierFactory {
    init {
        MinecraftVersion.V1211.requireCurrent()
    }

    @Suppress("USELESS_CAST")
    override fun create(namespace: String, path: String): CommonIdentifier =
        ResourceLocation.fromNamespaceAndPath(namespace, path) as CommonIdentifier

    @Suppress("USELESS_CAST")
    override fun parse(value: String): CommonIdentifier =
        ResourceLocation.parse(value) as CommonIdentifier
}
