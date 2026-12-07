import settingdust.lazyyyyy.minecraft.pack_resources_cache.PackView
import settingdust.lazyyyyy.minecraft.pack_resources_cache.openZipPackView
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
            )) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.encodeToByteArray())
                zip.closeEntry()
            }
        }
        val identity = Any()
        openZipPackView(identity, archive, "base/$textures").use { nested ->
            openZipPackView(identity, archive, "overlay").use { overlay ->
                val base = openZipPackView(identity, archive, "base")
                base.use {
                    check(it.files(textures).toSet() == setOf("sky.png", "block/stone.png"))
                    check(it.children("assets") == setOf("empty", "example"))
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
        openZipPackView(Any(), archive.resolveSibling("missing-${archive.fileName}"), "").use {
            check(runCatching { it.children("") }.exceptionOrNull() is IOException)
        }
    } finally {
        Files.delete(archive)
    }
    println("PackViewTest passed")
}
