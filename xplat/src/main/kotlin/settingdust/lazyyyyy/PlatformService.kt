package settingdust.lazyyyyy

import java.nio.file.Path
import java.util.*

val minecraftHasEarlyError by lazy {
    try {
        PlatformService.hasEarlyError()
    } catch (e: Throwable) {
        Lazyyyyy.logger.error(e)
        true
    }
}

interface PlatformService {
    companion object : PlatformService by ServiceLoader.load(PlatformService::class.java).firstOrNull()
        ?: error("No platform service found")

    val configDir: Path

    fun isModLoaded(modId: String): Boolean

    fun hasEarlyError(): Boolean
}