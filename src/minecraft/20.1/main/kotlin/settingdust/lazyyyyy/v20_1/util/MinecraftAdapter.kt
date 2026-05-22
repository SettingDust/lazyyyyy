package settingdust.lazyyyyy.v20_1.util

import settingdust.lazyyyyy.util.MinecraftAdapter
import settingdust.lazyyyyy.util.MinecraftVersion

class MinecraftAdapter : MinecraftAdapter {
    init {
        MinecraftVersion.V1201.requireCurrent()
    }
}