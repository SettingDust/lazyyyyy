package settingdust.lazyyyyy.minecraft.pack_resources_cache

import com.google.common.hash.Hashing
import com.google.common.io.ByteSource
import com.google.common.io.ByteStreams
import com.google.common.io.CountingOutputStream
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.encodeToStream
import java.io.IOException
import java.nio.file.*
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

@OptIn(ExperimentalSerializationApi::class)
internal class DirectorySnapshots private constructor(private val root: Path, private val archiveHash: String) {
    @Serializable
    private data class Record(
        val version: Int,
        val archive: String,
        val directory: String,
        val children: Map<String, EntryKind>,
    )

    companion object {
        private const val VERSION = 3
        private const val MAX_BYTES = 16 * 1024 * 1024
        private val storageRoot = Path.of(".cache", "lazyyyyy", "pack-cache")
        private val murmur = Hashing.murmur3_128()

        fun forArchive(archive: Path, storage: Path = storageRoot): DirectorySnapshots? = try {
            val source = object : ByteSource() {
                override fun openStream() = Files.newInputStream(archive)
            }
            val hash = source.hash(murmur).toString()
            DirectorySnapshots(storage.resolve(hash), hash)
        } catch (_: IOException) {
            null
        }

        private fun hash(text: String) = murmur.hashString(text, Charsets.UTF_8).toString()
    }

    private fun file(path: String) = root.resolve(hash(path) + ".json.gz")

    fun load(path: String): Map<String, EntryKind>? = try {
        val record = Files.newInputStream(file(path)).buffered().use { raw ->
            GZIPInputStream(raw).use { gzip ->
                val limited = ByteStreams.limit(gzip, MAX_BYTES.toLong())
                val decoded = Json.decodeFromStream<Record>(limited)
                require(gzip.read() == -1)
                decoded
            }
        }
        require(record.version == VERSION && record.archive == archiveHash && record.directory == path)
        for (name in record.children.keys) {
            require(name.isNotEmpty() && '/' !in name)
            requireRelative(name)
        }
        record.children
    } catch (_: IOException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    fun save(path: String, children: Map<String, EntryKind>) {
        try {
            Files.createDirectories(root)
            val temp = Files.createTempFile(root, "range-", ".tmp")
            try {
                Files.newOutputStream(temp).buffered().use { raw ->
                    GZIPOutputStream(raw).use { gzip ->
                        val counted = CountingOutputStream(gzip)
                        Json.encodeToStream(Record(VERSION, archiveHash, path, children), counted)
                        if (counted.count > MAX_BYTES) return
                    }
                }
                Files.move(temp, file(path), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } finally {
                Files.deleteIfExists(temp)
            }
        } catch (_: IOException) {
            // Optional persistence must leave the in-memory result available.
        }
    }
}
