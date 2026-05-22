package settingdust.lazyyyyy.forge.util

import net.minecraftforge.fml.loading.LoadingModList

class MinecraftVersionNameProvider : settingdust.lazyyyyy.util.MinecraftVersionNameProvider {
    override fun currentVersionName(): String = LoadingModList.get()
        .getModFileById("minecraft")
        .versionString()
}