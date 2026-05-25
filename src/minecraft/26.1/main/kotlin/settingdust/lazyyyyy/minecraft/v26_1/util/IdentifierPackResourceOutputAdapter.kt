package settingdust.lazyyyyy.minecraft.v26_1.util

import net.minecraft.resources.Identifier
import net.minecraft.server.packs.PackResources
import net.minecraft.server.packs.resources.IoSupplier
import settingdust.lazyyyyy.minecraft.util.PackResourceOutputAdapter
import settingdust.lazyyyyy.util.CommonIdentifier
import java.io.InputStream

class IdentifierPackResourceOutputAdapter : PackResourceOutputAdapter {
    override fun acceptResource(
        output: PackResources.ResourceOutput,
        location: CommonIdentifier,
        resource: IoSupplier<InputStream>,
    ) {
        output.accept(location as Identifier, resource)
    }
}