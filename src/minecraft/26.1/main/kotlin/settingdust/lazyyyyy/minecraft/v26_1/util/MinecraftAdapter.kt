package settingdust.lazyyyyy.minecraft.v26_1.util

import settingdust.lazyyyyy.bootstrap.util.MinecraftAdapter as MinecraftAdapterService
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

class MinecraftAdapter : MinecraftAdapterService {
    init {
        MinecraftVersion.V26.requireCurrent()
    }
}