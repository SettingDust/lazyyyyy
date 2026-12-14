package settingdust.lazyyyyy.minecraft.v21_1.util

import net.minecraft.resources.ResourceLocation
import settingdust.lazyyyyy.bootstrap.util.CommonIdentifier
import settingdust.lazyyyyy.bootstrap.util.IdentifierFactory as IdentifierFactoryService
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

class IdentifierFactory : IdentifierFactoryService {
    init {
        MinecraftVersion.V1_21.requireCurrent()
    }

    @Suppress("CAST_NEVER_SUCCEEDS")
    override fun create(namespace: String, path: String): CommonIdentifier =
        ResourceLocation.fromNamespaceAndPath(namespace, path) as CommonIdentifier

    @Suppress("CAST_NEVER_SUCCEEDS")
    override fun parse(value: String): CommonIdentifier =
        ResourceLocation.parse(value) as CommonIdentifier
}