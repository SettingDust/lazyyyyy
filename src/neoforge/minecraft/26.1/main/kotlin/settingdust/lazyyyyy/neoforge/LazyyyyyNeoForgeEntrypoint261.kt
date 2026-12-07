package settingdust.lazyyyyy.neoforge

import dev.nyon.klf.MOD_BUS
import settingdust.lazyyyyy.util.Entrypoint
import settingdust.lazyyyyy.util.MinecraftVersion

class LazyyyyyNeoForgeEntrypoint261 : Entrypoint {
    init {
        MinecraftVersion.V261.requireCurrent()
        @Suppress("RedundantRequireNotNullCall")
        requireNotNull(MOD_BUS)
    }

    override fun onConstruct() {
    }
}