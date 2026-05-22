package settingdust.lazyyyyy.minecraft.util

import net.minecraft.server.packs.PackResources
import net.minecraft.server.packs.resources.IoSupplier
import java.io.InputStream

expect fun PackResources.ResourceOutput.acceptResource(location: Identifier, resource: IoSupplier<InputStream>)
