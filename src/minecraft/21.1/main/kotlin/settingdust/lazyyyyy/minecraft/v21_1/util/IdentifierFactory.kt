package settingdust.lazyyyyy.minecraft.v21_1.util

import net.minecraft.resources.ResourceLocation
import settingdust.lazyyyyy.util.CommonIdentifier
import settingdust.lazyyyyy.util.IdentifierFactory as IdentifierFactoryService
import settingdust.lazyyyyy.util.MinecraftVersion

class IdentifierFactory : IdentifierFactoryService {
    init {
        MinecraftVersion.V1211.requireCurrent()
    }

    @Suppress("CAST_NEVER_SUCCEEDS")
    override fun create(namespace: String, path: String): CommonIdentifier =
        ResourceLocation.fromNamespaceAndPath(namespace, path) as CommonIdentifier

    @Suppress("CAST_NEVER_SUCCEEDS")
    override fun parse(value: String): CommonIdentifier =
        ResourceLocation.parse(value) as CommonIdentifier
}