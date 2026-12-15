package settingdust.lazyyyyy.minecraft.v26_1.util

import net.minecraft.resources.Identifier
import settingdust.lazyyyyy.bootstrap.util.CommonIdentifier
import settingdust.lazyyyyy.bootstrap.util.IdentifierFactory as IdentifierFactoryService
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

class IdentifierFactory : IdentifierFactoryService {
    init {
        MinecraftVersion.V26.requireCurrent()
    }

    @Suppress("USELESS_CAST")
    override fun create(namespace: String, path: String): CommonIdentifier =
        Identifier.fromNamespaceAndPath(namespace, path) as CommonIdentifier

    @Suppress("USELESS_CAST")
    override fun parse(value: String): CommonIdentifier =
        Identifier.parse(value) as CommonIdentifier
}