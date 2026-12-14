package settingdust.lazyyyyy.neoforge

import dev.nyon.klf.MOD_BUS
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import settingdust.lazyyyyy.bootstrap.Lazyyyyy
import settingdust.lazyyyyy.bootstrap.util.Entrypoint
import settingdust.lazyyyyy.minecraft.config.registerFeatureConfigUiIfAvailable

@Mod(Lazyyyyy.ID)
object LazyyyyyNeoForge {
    init {
        Entrypoint.construct()
        MOD_BUS.apply {
            addListener<FMLCommonSetupEvent> {
                Entrypoint.init()
            }
            addListener<FMLClientSetupEvent> { event ->
                Entrypoint.clientInit()
                event.enqueueWork { registerFeatureConfigUiIfAvailable() }
            }
        }
    }
}
