package settingdust.lazyyyyy.minecraft.pack_resources_cache

import java.io.IOException
import java.io.InputStream
import java.nio.file.FileSystem
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.NotDirectoryException
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributes
import java.util.IdentityHashMap
import java.util.concurrent.Executors
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

private val archives = IdentityHashMap<Any, ZipIndex>()
private val workers = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors().coerceIn(2, 8)) {
    Thread(it, "Lazyyyyy ZIP index").apply { isDaemon = true }
}

fun openZipPackView(identity: Any, archive: Path, prefix: String): PackView {
    requireRelative(prefix)
    return synchronized(archives) {
        val index = archives.getOrPut(identity) { ZipIndex(archive) }
        index.lock.withLock {
            index.schedule(prefix)
            index.views++
        }
        ZipView(identity, index, prefix)
    }
}

private fun requireRelative(path: String) {
    require(path.isEmpty() || path.split('/').none { it.isEmpty() || it == "." || it == ".." }) {
        "Invalid pack path: $path"
    }
}

private fun String.child(path: String) = when {
    isEmpty() -> path
    path.isEmpty() -> this
    else -> "$this/$path"
}

private class ZipView(val identity: Any, val index: ZipIndex, val prefix: String) : PackView {
    private var closed = false

    private fun resolve(path: String): String {
        requireRelative(path)
        return prefix.child(path)
    }

    private fun ensureOpen() {
        if (closed) throw IOException("Pack closed")
    }

    private fun directory(path: String) = index.lock.withLock {
        ensureOpen()
        val scan = index.schedule(path)
        while (scan.result == null) {
            try {
                index.changed.await()
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
                throw IOException(e)
            }
            ensureOpen()
        }
        scan.result!!.getOrThrow()
    }

    override fun children(directory: String) = directory(resolve(directory)).keys.toSet()

    override fun contains(path: String): Boolean {
        val full = resolve(path)
        return full.substringAfterLast('/') in directory(full.substringBeforeLast('/', ""))
    }

    override fun files(directory: String): List<String> = buildList {
        val root = resolve(directory)
        val pending = ArrayDeque<String>()
        pending.addLast("")
        while (pending.isNotEmpty()) {
            val parent = pending.removeFirst()
            for ((name, isDirectory) in directory(root.child(parent))) {
                val relative = parent.child(name)
                if (isDirectory) pending.addLast(relative) else add(relative)
            }
        }
    }

    override fun read(path: String): InputStream = index.lock.withLock {
        ensureOpen()
        Files.newInputStream(index.root.resolve(resolve(path)))
    }

    override fun close() {
        synchronized(archives) {
            index.lock.withLock {
                if (closed) return
                closed = true
                index.changed.signalAll()
                if (--index.views == 0) {
                    archives.remove(identity)
                    index.closeIfUnused()
                }
            }
        }
    }
}

private class DirectoryScan(var result: Result<Map<String, Boolean>>? = null)

private class ZipIndex(val archive: Path) {
    val lock = ReentrantLock()
    val changed = lock.newCondition()
    var views = 0
    private var scanning = 0
    private val directories = mutableMapOf<String, DirectoryScan>()
    private var fs: FileSystem? = null
    val root: Path get() = lock.withLock {
        (fs ?: FileSystems.newFileSystem(archive).also { fs = it }).getPath("/")
    }

    // Called under lock. Each directory gets one task across all overlapping views.
    fun schedule(path: String): DirectoryScan = directories.getOrPut(path) {
        DirectoryScan().also { scan -> workers.execute { scan(path, scan) } }
    }

    private fun scan(path: String, scan: DirectoryScan) {
        lock.withLock {
            if (views == 0) return
            scanning++
        }
        try {
            val entries = try {
                val directory = root.resolve(path)
                try {
                    Files.newDirectoryStream(directory).use { children ->
                        children.associate { it.fileName.toString() to Files.readAttributes(it, BasicFileAttributes::class.java).isDirectory }
                    }
                } catch (_: NoSuchFileException) {
                    emptyMap()
                } catch (_: NotDirectoryException) {
                    emptyMap()
                }
            } catch (e: Exception) {
                throw IOException("Could not index $path", e)
            }
            lock.withLock {
                scan.result = Result.success(entries)
                if (views > 0) entries.forEach { (name, folder) -> if (folder) schedule(path.child(name)) }
            }
        } catch (e: IOException) {
            lock.withLock { scan.result = Result.failure(e) }
        } finally {
            lock.withLock {
                scanning--
                changed.signalAll()
                closeIfUnused()
            }
        }
    }

    fun closeIfUnused() {
        if (views == 0 && scanning == 0) {
            try {
                fs?.close()
            } catch (e: IOException) {
                System.getLogger(ZipIndex::class.java.name).log(System.Logger.Level.WARNING, "Closing ZIP index", e)
            }
        }
    }
}
