package cloche.standard

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.*
import java.io.ByteArrayOutputStream
import java.util.jar.Manifest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** JarJar discovers descendants before Preloading Tricks filters their parent. */
@CacheableTask
abstract class ForgeVariantJar : DefaultTask() {
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE)
    abstract val inputJar: RegularFileProperty

    @get:OutputFile
    abstract val outputJar: RegularFileProperty

    @TaskAction
    fun mark() {
        val output = outputJar.get().asFile
        output.parentFile.mkdirs()
        output.writeBytes(markJar(inputJar.get().asFile.readBytes()))
    }

    private fun markJar(bytes: ByteArray): ByteArray {
        val result = ByteArrayOutputStream()
        var marked = false
        ZipInputStream(bytes.inputStream()).use { input ->
            ZipOutputStream(result).use { out ->
                while (true) {
                    val entry = input.nextEntry ?: break
                    val name = entry.name
                    require(!name.uppercase().matches(Regex("META-INF/[^/]+[.](SF|RSA|DSA|EC)"))) {
                        "Cannot add ForgeVariant to signed library: $name"
                    }
                    out.putNextEntry(ZipEntry(name).apply { time = 0 })
                    when {
                        name == "META-INF/MANIFEST.MF" -> {
                            val manifest = Manifest(input)
                            manifest.mainAttributes.putValue("ForgeVariant", "LexForge")
                            manifest.write(out)
                            marked = true
                        }
                        name.endsWith(".jar") -> out.write(markJar(input.readBytes()))
                        else -> input.copyTo(out)
                    }
                    out.closeEntry()
                }
            }
        }
        require(marked) { "Expected a manifest in the Forge library" }
        return result.toByteArray()
    }
}
