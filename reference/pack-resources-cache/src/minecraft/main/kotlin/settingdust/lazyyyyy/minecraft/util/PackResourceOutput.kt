package settingdust.lazyyyyy.minecraft.util

import net.minecraft.server.packs.PackResources
import net.minecraft.server.packs.resources.IoSupplier
import settingdust.lazyyyyy.util.CommonIdentifier
import settingdust.lazyyyyy.util.ServiceLoaderUtil
import java.io.InputStream

interface PackResourceOutputAdapter {
    companion object {
        private val service: PackResourceOutputAdapter =
            ServiceLoaderUtil.findService(PackResourceOutputAdapter::class.java)

        fun accept(
            output: PackResources.ResourceOutput,
            location: CommonIdentifier,
            resource: IoSupplier<InputStream>
        ) = service.acceptResource(output, location, resource)
    }

    fun acceptResource(
        output: PackResources.ResourceOutput,
        location: CommonIdentifier,
        resource: IoSupplier<InputStream>
    )
}
