package settingdust.lazyyyyy.minecraft.v26_1.util

import settingdust.lazyyyyy.util.MinecraftAdapter as MinecraftAdapterService
import settingdust.lazyyyyy.util.MinecraftVersion

class MinecraftAdapter : MinecraftAdapterService {
    init {
        MinecraftVersion.V261.requireCurrent()
    }
}