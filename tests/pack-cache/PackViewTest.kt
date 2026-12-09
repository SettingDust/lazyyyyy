import settingdust.lazyyyyy.minecraft.pack_resources_cache.PackView
import settingdust.lazyyyyy.minecraft.pack_resources_cache.openZipPackView
import settingdust.lazyyyyy.minecraft.pack_resources_cache.openDirectoryPackView
import settingdust.lazyyyyy.minecraft.pack_resources_cache.CacheSharing
import settingdust.lazyyyyy.minecraft.pack_resources_cache.DirectorySnapshots
import settingdust.lazyyyyy.minecraft.pack_resources_cache.EntryKind
import settingdust.lazyyyyy.minecraft.pack_resources_cache.indexChildren
import kotlinx.coroutines.runBlocking
import java.io.IOException
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private fun PackView.text(path: String) = read(path).bufferedReader().use { it.readText() }

fun main() {
    val archive = Files.createTempFile("pack-view", ".zip")
    val textures = "assets/example/textures"
    val sky = "$textures/sky.png"
    try {
        ZipOutputStream(Files.newOutputStream(archive)).use { zip ->
            for ((name, content) in mapOf(
                "base/$sky" to "base",
                "base/$textures/block/stone.png" to "stone",
                "base/${textures}_extra/debug.png" to "debug",
                "overlay/$sky" to "overlay",
                "base/assets/empty/" to "",
                "base/assets/ordinary" to "file",
            )) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.encodeToByteArray())
                zip.closeEntry()
            }
        }
        openZipPackView(archive, "base/$textures").use { nested ->
            openZipPackView(archive, "overlay").use { overlay ->
                val base = openZipPackView(archive, "base")
                base.use {
                    check(it.files(textures).toSet() == setOf("sky.png", "block/stone.png"))
                    check(it.children("assets") == setOf("empty", "example", "ordinary"))
                    check(it.childDirectories("assets") == setOf("empty", "example"))
                    check(it.isFile(sky))
                    check(!it.isFile("$textures/block"))
                    check(!it.isFile("assets/empty"))
                    check(!it.isFile("assets/missing"))
                    check(it.files("assets/empty").isEmpty())
                    check("$textures/block/stone.png" !in overlay)
                    check(nested.text("sky.png") == it.text(sky))
                    check(it.text(sky) == "base")
                }
                check(runCatching { sky in base }.exceptionOrNull() is IOException)
                base.close()
                check(sky in overlay && overlay.text(sky) == "overlay")
            }
        }
        openZipPackView(archive.resolveSibling("missing-${archive.fileName}"), "").use {
            check(runCatching { it.children("") }.exceptionOrNull() is IOException)
        }
    } finally {
        Files.delete(archive)
    }
    val folder = Files.createTempDirectory("pack-view")
    try {
        val base = Files.createDirectories(folder.resolve("base/assets/example"))
        Files.writeString(base.resolve("sky.png"), "folder")
        openDirectoryPackView(folder, "base").use { view ->
            check(view.children("assets") == setOf("example"))
            check(view.files("assets") == listOf("example/sky.png"))
            check("assets/example/sky.png" in view)
            check(view.text("assets/example/sky.png") == "folder")
            Files.writeString(base.resolve("new.png"), "new")
            openDirectoryPackView(folder.resolve("."), "base").use { shared ->
                check("assets/example/new.png" !in shared)
            }
            openDirectoryPackView(folder, "base", CacheSharing.Private).use { privateView ->
                check("assets/example/new.png" in privateView)
            }
        }
        openDirectoryPackView(folder, "base").use { reopened ->
            check("assets/example/new.png" in reopened)
        }
        val vanished = Files.createFile(base.resolve("vanished"))
        val listed = listOf(base.resolve("sky.png"), vanished)
        Files.delete(vanished)
        check(runCatching { runBlocking { indexChildren(listed) } }.exceptionOrNull() is java.nio.file.NoSuchFileException)

        val storage = folder.resolve("snapshots")
        val content = base.resolve("sky.png")
        val store = checkNotNull(DirectorySnapshots.forArchive(content, storage))
        store.save("assets/empty", emptyMap())
        check(store.load("assets/empty") == emptyMap<String, EntryKind>())
        check(store.load("assets/missing") == null)
        val record = Files.walk(storage).use { it.filter(Files::isRegularFile).findFirst().orElseThrow() }
        Files.write(record, Files.readAllBytes(record).copyOf(12))
        check(store.load("assets/empty") == null)
        store.save("assets/empty", mapOf("sky.png" to EntryKind.FILE))
        check(store.load("assets/empty") == mapOf("sky.png" to EntryKind.FILE))
        Files.writeString(content, "updated")
        check(DirectorySnapshots.forArchive(content, storage)?.load("assets/empty") == null)
    } finally {
        folder.toFile().deleteRecursively()
    }
    println("PackViewTest passed")
}
