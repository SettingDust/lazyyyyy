package settingdust.lazyyyyy.neoforge

import dev.nyon.klf.MOD_BUS
import settingdust.lazyyyyy.bootstrap.util.Entrypoint
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

class LazyyyyyNeoForgeEntrypoint261 : Entrypoint {
    init {
        MinecraftVersion.V26.requireCurrent()
        @Suppress("RedundantRequireNotNullCall")
        requireNotNull(MOD_BUS)
    }

    override fun onConstruct() {
    }
}