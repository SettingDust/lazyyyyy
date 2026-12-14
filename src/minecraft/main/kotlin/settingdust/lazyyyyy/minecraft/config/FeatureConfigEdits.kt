package settingdust.lazyyyyy.minecraft.config

import settingdust.lazyyyyy.bootstrap.api.config.FeatureConfig
import settingdust.lazyyyyy.bootstrap.util.TriState
import java.io.IOException
import java.io.StringWriter
import java.nio.file.Path
import java.util.Properties
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

/** Writes pending UI edits without changing the active early configuration. */
object FeatureConfigEdits {
    @JvmStatic
    @Throws(IOException::class)
    fun save(config: FeatureConfig, changes: Map<String, TriState>) {
        val known = config.definitions.mapTo(HashSet()) { it.name() }
        require(known.containsAll(changes.keys)) { "Unknown feature key" }
        save(config.filePath, changes)
    }

    @JvmStatic
    @Throws(IOException::class)
    fun save(file: Path, changes: Map<String, TriState>) {
        if (changes.isEmpty()) return
        val original = if (file.exists()) file.readText() else ""
        val updated = merge(original, changes)
        file.parent?.createDirectories()
        file.writeText(updated)
    }

    @JvmStatic
    @Throws(IOException::class)
    fun merge(original: String, changes: Map<String, TriState>): String {
        val blocks = logicalLines(original).toMutableList()
        val lastIndexByKey = mutableMapOf<String, Int>()
        blocks.forEachIndexed { index, block ->
            val properties = Properties()
            try {
                properties.load(block.reader())
            } catch (e: IllegalArgumentException) {
                throw IOException("Invalid properties syntax", e)
            }
            properties.stringPropertyNames().forEach { lastIndexByKey[it] = index }
        }

        val newline = lineEndings.firstOrNull { it in original } ?: System.lineSeparator()
        for ((key, value) in changes) {
            val entry = encodeEntry(key, value)
            val index = lastIndexByKey[key]
            if (index != null) {
                blocks[index] = entry + blocks[index].lineEnding()
            } else {
                blocks.lastOrNull()?.let { tail ->
                    if (tail.lineEnding().isEmpty()) blocks += newline
                    // Keep the new key out of an unfinished continuation at EOF.
                    if (tail.removeSuffix(tail.lineEnding()).hasContinuation()) blocks += newline
                }
                blocks += entry + newline
            }
        }
        return blocks.joinToString("")
    }

    private val lineEndings = listOf("\r\n", "\n", "\r")

    private fun String.lineEnding() = lineEndings.firstOrNull { endsWith(it) }.orEmpty()

    private fun String.hasContinuation() =
        takeLastWhile { it == '\\' }.length % 2 != 0

    private fun logicalLines(text: String): Sequence<String> = sequence {
        var start = 0
        var lineStart = 0
        while (lineStart < text.length) {
            val end = text.indexOfAny(charArrayOf('\r', '\n'), lineStart).let { if (it < 0) text.length else it }
            val next = when {
                end == text.length -> end
                text.startsWith("\r\n", end) -> end + "\r\n".length
                else -> end + 1
            }
            val line = text.substring(lineStart, end)
            val firstChar = line.trimStart(' ', '\t', '\u000c').firstOrNull()
            val comment = lineStart == start && (firstChar == null || firstChar == '#' || firstChar == '!')
            if (comment || !line.hasContinuation() || next == text.length) {
                yield(text.substring(start, next))
                start = next
            }
            lineStart = next
        }
    }

    private fun encodeEntry(key: String, value: TriState): String {
        val writer = StringWriter()
        Properties().apply { setProperty(key, value.name.lowercase()) }.store(writer, null)
        // Properties.store prepends a timestamp and terminates the entry with a newline.
        return writer.toString().substringAfter('\n').trimEnd('\r', '\n')
    }
}
