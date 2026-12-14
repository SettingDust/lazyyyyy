package settingdust.lazyyyyy.neoforge

import dev.nyon.klf.MOD_BUS
import settingdust.lazyyyyy.bootstrap.util.Entrypoint
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

class LazyyyyyNeoForgeEntrypoint211 : Entrypoint {
    init {
        MinecraftVersion.V1_21.requireCurrent()
        @Suppress("RedundantRequireNotNullCall")
        requireNotNull(MOD_BUS)
    }

    override fun onConstruct() {
    }
}