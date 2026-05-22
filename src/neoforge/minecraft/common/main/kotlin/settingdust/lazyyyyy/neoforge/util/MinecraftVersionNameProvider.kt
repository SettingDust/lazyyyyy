package settingdust.lazyyyyy.neoforge.util

import net.neoforged.fml.loading.LoadingModList

class MinecraftVersionNameProvider : settingdust.lazyyyyy.util.MinecraftVersionNameProvider {
    override fun currentVersionName(): String = LoadingModList.get()
        .getModFileById("minecraft")
        .versionString()
}