package settingdust.lazyyyyy.minecraft.util

import net.minecraft.server.packs.PackResources
import net.minecraft.server.packs.resources.IoSupplier
import settingdust.lazyyyyy.util.CommonIdentifier
import java.io.InputStream

expect fun PackResources.ResourceOutput.acceptResource(location: CommonIdentifier, resource: IoSupplier<InputStream>)
