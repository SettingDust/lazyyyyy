package settingdust.lazyyyyy.minecraft.pack_resources_cache

import kotlinx.coroutines.*
import settingdust.lazyyyyy.minecraft.LazyyyyyMixinConfig
import java.io.IOException
import java.nio.file.*
import java.nio.file.attribute.BasicFileAttributes
import java.util.concurrent.ConcurrentHashMap

enum class CacheSharing {
    ByRoot {
        override fun acquire(root: Path, create: (Path?) -> PackCache) = openCaches.getOrPut(root) { create(root) }
    },
    Private {
        override fun acquire(root: Path, create: (Path?) -> PackCache) = create(null)
    };

    internal abstract fun acquire(root: Path, create: (Path?) -> PackCache): PackCache
}

internal enum class EntryKind { FILE, DIRECTORY }

private val openCaches = mutableMapOf<Path, PackCache>()
private val scanner = Dispatchers.IO.limitedParallelism(Runtime.getRuntime().availableProcessors().coerceIn(2, 8))

@JvmOverloads
fun openZipPackView(archive: Path, prefix: String, sharing: CacheSharing = CacheSharing.ByRoot): PackView =
    openView(archive.toAbsolutePath().normalize(), prefix, sharing) { key ->
        var fs: FileSystem? = null
        val snapshots by lazy {
            if (LazyyyyyMixinConfig.shouldApplyFeature(LazyyyyyMixinConfig.FEATURE_PACK_RESOURCES_CACHE_PERSISTENCE)) {
                DirectorySnapshots.forArchive(archive)
            } else null
        }
        PackCache(key, { FileSystems.newFileSystem(archive).also { fs = it }.getPath("/") },
            { fs?.close() }, snapshots = { snapshots })
    }

fun openDirectoryPackView(root: Path, prefix: String = "", sharing: CacheSharing = CacheSharing.ByRoot): PackView {
    val base = root.toAbsolutePath().normalize()
    return openView(base, prefix, sharing) { key ->
        PackCache(key, { base }, {}, checkPath = { path ->
            var part = base
            for (name in base.relativize(path)) {
                part = part.resolve(name)
                if (Files.isSymbolicLink(part)) throw NoSuchFileException(part.toString())
            }
        })
    }
}

private fun openView(root: Path, prefix: String, sharing: CacheSharing, create: (Path?) -> PackCache): PackView {
    requireRelative(prefix)
    return synchronized(openCaches) {
        val cache = sharing.acquire(root, create)

        cache.views++
        cache.directory(prefix)
        PackView(cache, prefix)
    }
}

internal class PackCache(
    private val sharedRoot: Path?,
    openRoot: () -> Path,
    release: () -> Unit,
    private val checkPath: (Path) -> Unit = {},
    private val snapshots: () -> DirectorySnapshots? = { null },
) {
    private val lifetime = SupervisorJob()
    private val scope = CoroutineScope(lifetime + scanner + CoroutineName("Pack cache"))
    private val directories = ConcurrentHashMap<String, Deferred<Map<String, EntryKind>>>()
    private val root by lazy(openRoot)
    internal var views = 0

    init {
        lifetime.invokeOnCompletion {
            try {
                release()
            } catch (e: IOException) {
                System.getLogger(PackCache::class.java.name).log(System.Logger.Level.WARNING, "Closing pack cache", e)
            }
        }
    }

    fun resolve(path: String): Path = root.resolve(path).also(checkPath)

    fun directory(path: String): Deferred<Map<String, EntryKind>> = directories.computeIfAbsent(path) {
        scope.async {
            val entries: Map<String, EntryKind> = try {
                val folder = root.resolve(path)
                val store = snapshots()
                store?.load(path) ?: scanDirectory(folder).also { store?.save(path, it) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                throw IOException("Could not index $path", e)
            }
            for ([name, kind] in entries) {
                ensureActive()
                if (kind == EntryKind.DIRECTORY) directory(path.child(name))
            }
            entries
        }
    }

    private suspend fun scanDirectory(folder: Path): Map<String, EntryKind> {
        val children = try {
            checkPath(folder)
            withContext(Dispatchers.IO) {
                Files.newDirectoryStream(folder)
            }
        } catch (_: NoSuchFileException) {
            return emptyMap()
        } catch (_: NotDirectoryException) {
            return emptyMap()
        }
        return children.use { indexChildren(it) }
    }

    fun releaseView() {
        synchronized(openCaches) {
            if (--views > 0) return
            sharedRoot?.let { openCaches.remove(it, this) }
        }
        lifetime.cancel()
    }
}

internal suspend fun indexChildren(children: Iterable<Path>): Map<String, EntryKind> = buildMap {
    for (child in children) {
        currentCoroutineContext().ensureActive()
        val attrs = Files.readAttributes(child, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
        val kind = when {
            attrs.isDirectory -> EntryKind.DIRECTORY
            attrs.isRegularFile -> EntryKind.FILE
            else -> continue
        }
        put(child.fileName.toString(), kind)
    }
}
