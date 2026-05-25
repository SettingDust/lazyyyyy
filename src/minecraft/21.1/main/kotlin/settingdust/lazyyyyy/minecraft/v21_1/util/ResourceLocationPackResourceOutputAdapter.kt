package settingdust.lazyyyyy.minecraft.v21_1.util

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.PackResources
import net.minecraft.server.packs.resources.IoSupplier
import settingdust.lazyyyyy.minecraft.util.PackResourceOutputAdapter
import settingdust.lazyyyyy.util.CommonIdentifier
import java.io.InputStream

class ResourceLocationPackResourceOutputAdapter : PackResourceOutputAdapter {
    override fun acceptResource(
        output: PackResources.ResourceOutput,
        location: CommonIdentifier,
        resource: IoSupplier<InputStream>,
    ) {
        output.accept(location as ResourceLocation, resource)
    }
}