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
        val source = ClassFile.of().parse(entry.file.toPath()).findAttribute(Attributes.sourceFile())
            .orElse(null)?.sourceFile()?.stringValue() ?: return@Spec false
        val packagePath = entry.path.substringBeforeLast('/', "")
        (if (packagePath.isEmpty()) source else "$packagePath/$source") in sharedFiles
    })
}
