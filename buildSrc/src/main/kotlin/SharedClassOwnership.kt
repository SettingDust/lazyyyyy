package cloche.standard

import java.io.File
import java.lang.classfile.Attributes
import java.lang.classfile.ClassFile
import java.lang.classfile.ClassModel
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

    internal fun classes(file: File, expectedPaths: Set<String> = emptySet()) = java.util.zip.ZipFile(file).use { jar ->
        val missing = expectedPaths.toMutableSet()
        val found = mutableSetOf<String>()
        val classes = buildMap {
            for (entry in jar.entries().asSequence()) {
                if (!entry.name.endsWith(".class")) continue
                // Count expected paths even when a duplicate has different SourceFile metadata.
                if (entry.name in expectedPaths) {
                    require(missing.remove(entry.name)) { "$file: duplicate ${entry.name}" }
                }
                val model = ClassFile.of().parse(jar.getInputStream(entry).use { it.readBytes() })
                val source = sourcePath(entry.name, model) ?: continue
                if (source !in sources) continue
                found.add(source)
                require(put(entry.name, model) == null) { "$file: duplicate ${entry.name}" }
            }
        }
        require(missing.isEmpty()) { "$file: missing shared classes $missing" }
        require(found == sources) { "$file: missing shared sources ${sources - found}" }
        classes
    }
}

fun sharedClasses(vararg owners: SourceSet) = SharedClasses(owners)

private fun sourcePath(path: String, model: ClassModel): String? {
    val source = model.findAttribute(Attributes.sourceFile()).orElse(null)?.sourceFile()?.stringValue() ?: return null
    return path.substringBeforeLast('/', "").let { if (it.isEmpty()) source else "$it/$source" }
}

private fun ClassModel.abi() = buildSet {
    add("${flags().flagsMask()} ${superclass().map { it.asInternalName() }} ${interfaces().map { it.asInternalName() }}")
    fields().filterNot { it.flags().has(java.lang.reflect.AccessFlag.PRIVATE) }.forEach {
        val constant = it.findAttribute(Attributes.constantValue()).orElse(null)?.constant()?.constantValue()
        add("${it.flags().flagsMask()} ${it.fieldName()} ${it.fieldType()} $constant")
    }
    methods().filterNot { it.flags().has(java.lang.reflect.AccessFlag.PRIVATE) }.forEach {
        add("${it.flags().flagsMask()} ${it.methodName()} ${it.methodType()}")
    }
}

internal fun checkSharedClasses(provider: File, consumer: File, group: SharedClasses) {
    val supplied = group.classes(provider)
    val required = group.classes(consumer)
    compareSharedClasses(provider, consumer, supplied, required)
}

private fun compareSharedClasses(
    provider: File,
    consumer: File,
    supplied: Map<String, ClassModel>,
    required: Map<String, ClassModel>
) {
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
internal fun checkDeliveredClasses(archive: File, expected: File, group: SharedClasses) {
    val required = group.classes(expected)
    val supplied = group.classes(archive, required.keys)
    compareSharedClasses(archive, expected, supplied, required)
}
