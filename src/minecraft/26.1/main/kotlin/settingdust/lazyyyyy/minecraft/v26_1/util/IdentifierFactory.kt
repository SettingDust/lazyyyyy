package settingdust.lazyyyyy.minecraft.v26_1.util

import net.minecraft.resources.Identifier
import settingdust.lazyyyyy.util.CommonIdentifier
import settingdust.lazyyyyy.util.IdentifierFactory as IdentifierFactoryService
import settingdust.lazyyyyy.util.MinecraftVersion

class IdentifierFactory : IdentifierFactoryService {
    init {
        MinecraftVersion.V261.requireCurrent()
    }

    @Suppress("USELESS_CAST")
    override fun create(namespace: String, path: String): CommonIdentifier =
        Identifier.fromNamespaceAndPath(namespace, path) as CommonIdentifier

    @Suppress("USELESS_CAST")
    override fun parse(value: String): CommonIdentifier =
        Identifier.parse(value) as CommonIdentifier
}