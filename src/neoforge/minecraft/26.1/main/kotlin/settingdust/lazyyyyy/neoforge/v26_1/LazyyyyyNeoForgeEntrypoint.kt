package settingdust.lazyyyyy.neoforge.v26_1

import dev.nyon.klf.MOD_BUS
import settingdust.lazyyyyy.util.Entrypoint
import settingdust.lazyyyyy.util.MinecraftVersion

class LazyyyyyNeoForgeEntrypoint : Entrypoint {
    init {
        MinecraftVersion.V261.requireCurrent()
        @Suppress("RedundantRequireNotNullCall")
        requireNotNull(MOD_BUS)
    }

    override fun onConstruct() {
    }
}
