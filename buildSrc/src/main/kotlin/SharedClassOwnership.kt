package cloche.standard

import java.lang.classfile.Attributes
import java.lang.classfile.ClassFile
import org.gradle.api.file.CopySpec
import org.gradle.api.file.FileTreeElement
import org.gradle.api.specs.Spec
import org.gradle.api.tasks.SourceSet

/** Omit only classes compiled from a shared source already supplied by an older member. */
fun CopySpec.excludeClassesFrom(vararg owners: SourceSet) {
    val sharedFiles = buildSet {
        owners.forEach { owner ->
            owner.allSource.matching { include("**/*.java", "**/*.kt") }.visit {
                if (!isDirectory) add(relativePath.pathString)
            }
        }
    }
    exclude(Spec<FileTreeElement> { entry ->
        if (!entry.path.endsWith(".class")) return@Spec false
        sourcePath(entry.path, ClassFile.of().parse(entry.file.toPath())) in sharedFiles
    })
}

/** Explicit opt-in: callers guarantee loader visibility and a common mapping namespace. */
class SharedClasses internal constructor(internal val sources: Set<String>) {
    internal constructor(owners: Array<out SourceSet>) : this(buildSet {
        owners.forEach { owner ->
            owner.allSource.matching { include("**/*.java", "**/*.kt") }.visit {
                if (!isDirectory) require(add(relativePath.pathString)) { "Ambiguous shared source $relativePath" }
            }
        }
        require(isNotEmpty()) { "No shared sources" }
    })

    internal fun matches(entry: FileTreeElement): Boolean = entry.path.endsWith(".class") &&
        sourcePath(entry.path, ClassFile.of().parse(entry.file.toPath())) in sources

    internal fun classes(file: java.io.File) = java.util.zip.ZipFile(file).use { jar ->
        val found = mutableSetOf<String>()
        val classes = buildMap {
            for (entry in jar.entries().asSequence()) {
                if (!entry.name.endsWith(".class")) continue
                val model = ClassFile.of().parse(jar.getInputStream(entry).use { it.readBytes() })
                val source = sourcePath(entry.name, model) ?: continue
                if (source !in sources) continue
                found.add(source)
                require(put(entry.name, model) == null) { "$file: duplicate ${entry.name}" }
            }
        }
        require(found == sources) { "$file: missing shared sources ${sources - found}" }
        classes
    }
}

fun sharedClasses(vararg owners: SourceSet) = SharedClasses(owners)

private fun sourcePath(path: String, model: java.lang.classfile.ClassModel): String? {
    val source = model.findAttribute(Attributes.sourceFile()).orElse(null)?.sourceFile()?.stringValue() ?: return null
    return path.substringBeforeLast('/', "").let { if (it.isEmpty()) source else "$it/$source" }
}

private fun java.lang.classfile.ClassModel.abi() = buildSet {
    add("${flags().flagsMask()} ${superclass().map { it.asInternalName() }} ${interfaces().map { it.asInternalName() }}")
    fields().filterNot { it.flags().has(java.lang.reflect.AccessFlag.PRIVATE) }.forEach {
        val constant = it.findAttribute(Attributes.constantValue()).orElse(null)?.constant()?.constantValue()
        add("${it.flags().flagsMask()} ${it.fieldName()} ${it.fieldType()} $constant")
    }
    methods().filterNot { it.flags().has(java.lang.reflect.AccessFlag.PRIVATE) }.forEach {
        add("${it.flags().flagsMask()} ${it.methodName()} ${it.methodType()}")
    }
}

internal fun checkSharedClasses(provider: java.io.File, consumer: java.io.File, group: SharedClasses) {
    val supplied = group.classes(provider)
    val required = group.classes(consumer)
    require(supplied.keys == required.keys) {
        "$provider vs $consumer: shared classes differ: ${supplied.keys - required.keys}, ${required.keys - supplied.keys}"
    }
    required.forEach { (path, expected) ->
        val actual = supplied.getValue(path)
        require(actual.majorVersion() <= expected.majorVersion()) { "$provider: newer bytecode for $path than $consumer" }
        require(actual.abi() == expected.abi()) { "$provider: incompatible shared ABI for $path in $consumer" }
    }
}

/** Inspect the written outer archive, after project filters and relocations. */
internal fun checkDeliveredClasses(archive: java.io.File, expected: java.io.File, group: SharedClasses) {
    val paths = group.classes(expected).keys
    java.util.zip.ZipFile(archive).use { jar ->
        val counts = jar.entries().asSequence().map { it.name }.filter { it in paths }.groupingBy { it }.eachCount()
        val invalid = paths.filter { counts[it] != 1 }
        require(invalid.isEmpty()) { "$archive: expected exactly one shared class at each path: $invalid" }
    }
    checkSharedClasses(archive, expected, group)
}
