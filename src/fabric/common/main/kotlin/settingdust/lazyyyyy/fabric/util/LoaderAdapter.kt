package settingdust.lazyyyyy.fabric.util

import net.fabricmc.api.EnvType
import net.fabricmc.loader.api.FabricLoader
import settingdust.lazyyyyy.bootstrap.util.LoaderAdapter
import java.nio.file.Path

class LoaderAdapter : LoaderAdapter {
    override fun isClient() = FabricLoader.getInstance().environmentType === EnvType.CLIENT

    override fun gameDir(): Path = FabricLoader.getInstance().gameDir

    override fun isModLoaded(modId: String) = FabricLoader.getInstance().isModLoaded(modId)
}