package settingdust.lazyyyyy.v26_1.util

import settingdust.lazyyyyy.util.MinecraftAdapter
import settingdust.lazyyyyy.util.MinecraftVersion

class MinecraftAdapter : MinecraftAdapter {
    init {
        MinecraftVersion.V261.requireCurrent()
    }
}
