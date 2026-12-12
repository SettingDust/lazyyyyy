package settingdust.lazyyyyy.minecraft.v20_1.util

import settingdust.lazyyyyy.util.MinecraftAdapter as MinecraftAdapterService
import settingdust.lazyyyyy.util.MinecraftVersion

class MinecraftAdapter : MinecraftAdapterService {
    init {
        MinecraftVersion.V1_20_1.requireCurrent()
    }
}