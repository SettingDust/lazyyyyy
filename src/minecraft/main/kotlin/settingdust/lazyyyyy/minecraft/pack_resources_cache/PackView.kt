package settingdust.lazyyyyy.minecraft.pack_resources_cache

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.selects.select
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files

// Cache keys use slash-separated paths relative to the pack root; the empty key denotes the root.
internal fun requireRelative(path: String) {
    require(path.none { it == '\\' || it == ':' }) { "Invalid pack path: $path" }
    require(path.isEmpty() || path.split('/').none { it.isEmpty() || it == "." || it == ".." }) {
        "Invalid pack path: $path"
    }
}

internal fun String.child(path: String) = when {
    isEmpty() -> path
    path.isEmpty() -> this
    else -> "$this/$path"
}

class PackView internal constructor(private val cache: PackCache, private val prefix: String) : AutoCloseable {
    private val closed = CompletableDeferred<Unit>()

    private fun resolve(path: String): String {
        requireRelative(path)
        return prefix.child(path)
    }

    private fun ensureOpen() {
        if (closed.isCompleted) throw IOException("Pack closed")
    }

    private suspend fun directory(path: String): Map<String, EntryKind> {
        ensureOpen()
        return select {
            closed.onAwait { throw IOException("Pack closed") }
            cache.directory(path).onAwait { it }
        }
    }

    private fun <T> query(block: suspend () -> T): T = try {
        runBlocking { block() }
    } catch (e: InterruptedException) {
        Thread.currentThread().interrupt()
        throw IOException(e)
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw IOException("Pack closed", e)
    }

    @Throws(IOException::class)
    fun children(directory: String): Set<String> = query { directory(resolve(directory)).keys.toSet() }

    @Throws(IOException::class)
    fun childDirectories(directory: String): Set<String> = query {
        directory(resolve(directory)).filterValues { it == EntryKind.DIRECTORY }.keys
    }

    @Throws(IOException::class)
    operator fun contains(path: String): Boolean = entryKind(path) != null

    @Throws(IOException::class)
    fun isFile(path: String): Boolean = entryKind(path) == EntryKind.FILE

    private fun entryKind(path: String): EntryKind? = query {
        val full = resolve(path)
        directory(full.substringBeforeLast('/', ""))[full.substringAfterLast('/')]
    }

    @Throws(IOException::class)
    fun files(directory: String): List<String> = query {
        val root = resolve(directory)
        buildList {
            val pending = ArrayDeque<String>()
            pending.addLast("")
            while (pending.isNotEmpty()) {
                val parent = pending.removeFirst()
                for ((name, kind) in directory(root.child(parent))) {
                    val relative = parent.child(name)
                    when (kind) {
                        EntryKind.DIRECTORY -> pending.addLast(relative)
                        EntryKind.FILE -> add(relative)
                    }
                }
            }
        }
    }

    @Throws(IOException::class)
    fun read(path: String): InputStream = synchronized(this) {
        ensureOpen()
        Files.newInputStream(cache.resolve(resolve(path)))
    }

    override fun close() {
        synchronized(this) {
            if (closed.complete(Unit)) cache.releaseView()
        }
    }
}
