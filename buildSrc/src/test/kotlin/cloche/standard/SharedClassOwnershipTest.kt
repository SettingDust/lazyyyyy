package cloche.standard

import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.tools.ToolProvider
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SharedClassOwnershipTest {
    @get:Rule val tmp = TemporaryFolder()
    private val group = SharedClasses(setOf("sample/Core.java"))

    private fun jar(version: Int = 17, value: Int = 1, omit: String = "") = tmp.newFile().also { file ->
        val dir = tmp.newFolder()
        val src = dir.resolve("Core.java")
        src.writeText("package sample; public class Core { public static final int VALUE = $value; static class Nested {} }")
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null,
            "--release", version.toString(), "-d", dir.path, src.path))
        ZipOutputStream(file.outputStream()).use { zip ->
            dir.resolve("sample").listFiles()!!.filterNot { it.name == omit }.forEach {
                zip.putNextEntry(ZipEntry("sample/${it.name}"))
                zip.write(it.readBytes())
                zip.closeEntry()
            }
        }
    }

    @Test fun acceptsOlderProviderButNotNewerBytecode() {
        val old = jar()
        val modern = jar(21)
        checkSharedClasses(old, modern, group)
        checkDeliveredClasses(old, modern, group)
        assertThrows(IllegalArgumentException::class.java) { checkSharedClasses(modern, old, group) }
    }

    @Test fun rejectsMissingSourceNestedClassAndChangedConstant() {
        val full = jar()
        assertThrows(IllegalArgumentException::class.java) {
            checkSharedClasses(full, full, SharedClasses(setOf("sample/Missing.java")))
        }
        val incomplete = jar(omit = "Core\$Nested.class")
        val changed = jar(value = 2)
        for (verify in listOf(::checkSharedClasses, ::checkDeliveredClasses)) {
            val missing = assertThrows(IllegalArgumentException::class.java) { verify(incomplete, full, group) }
            assertTrue(missing.message.orEmpty().contains("sample/Core\$Nested.class"))
            assertThrows(IllegalArgumentException::class.java) { verify(changed, full, group) }
        }
    }
}
