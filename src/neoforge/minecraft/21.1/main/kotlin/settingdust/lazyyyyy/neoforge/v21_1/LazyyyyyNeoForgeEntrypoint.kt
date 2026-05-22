package settingdust.lazyyyyy.neoforge.v21_1

import dev.nyon.klf.MOD_BUS
import settingdust.lazyyyyy.util.Entrypoint
import settingdust.lazyyyyy.util.MinecraftVersion

class LazyyyyyNeoForgeEntrypoint : Entrypoint {
    init {
        MinecraftVersion.V1211.requireCurrent()
        @Suppress("RedundantRequireNotNullCall")
        requireNotNull(MOD_BUS)
    }

    override fun onConstruct() {
    }
}
