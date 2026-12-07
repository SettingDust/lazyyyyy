package settingdust.lazyyyyy.minecraft.pack_resources_cache

import java.io.IOException
import java.io.InputStream

/** Paths are relative to this pack's root. Listing files returns paths relative to the requested directory. */
interface PackView : AutoCloseable {
    @Throws(IOException::class)
    fun children(directory: String): Set<String>
    @Throws(IOException::class)
    operator fun contains(path: String): Boolean
    @Throws(IOException::class)
    fun files(directory: String): List<String>
    @Throws(IOException::class)
    fun read(path: String): InputStream
    override fun close()
}
