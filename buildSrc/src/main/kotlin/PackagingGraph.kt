package cloche.standard

import earth.terrarium.cloche.api.target.MinecraftTarget
import net.msrandom.minecraftcodev.includes.IncludedJarInfo
import org.gradle.api.Project
import org.gradle.api.file.RegularFile
import org.gradle.api.provider.Provider
import java.io.File

internal class ProductionRole(val target: MinecraftTarget, val compilation: NativeProducerAccess.Compilation) {
    val name get() = compilation.sourceSet().name
    val release = compilation.packaged().flatMap { it.archiveFile }
    var edges: List<NamedEdge>? = null
    lateinit var full: Provider<RegularFile>
}
internal class NamedEdge(val info: IncludedJarInfo, val role: ProductionRole?, val external: Provider<RegularFile>?)

/** Resolve actual release inputs after output directories have been assigned. */
internal class PackagingGraph(
    private val project: Project,
    private val packaging: PackagingScope?,
    private val development: DevelopmentRoles,
    val roles: List<ProductionRole>,
) {
    val parts = packaging?.parts?.values.orEmpty()
    val outputs = mutableMapOf<File, MutableSet<ProductionRole>>()
    init {
        roles.forEach { role ->
            listOf(role.compilation.raw(), role.compilation.packaged()).forEach { task ->
                outputs.getOrPut(task.get().archiveFile.get().asFile) { linkedSetOf() }.add(role)
            }
        }
    }
    private val partOutputs = parts.associateBy { it.release.get().asFile }
    private val finalFile = packaging?.finalOutput?.jar?.get()?.archiveFile?.get()?.asFile
    val releaseOrder = linkedSetOf<ProductionRole>()
    val releaseDependencies = mutableMapOf<ProductionRole, List<Any>>()
    private val releaseMembers = mutableMapOf<ProductionRole, Set<ProductionRole>>()
    val partRoles = mutableMapOf<ContainerScope, Set<ProductionRole>>()
    private val visitingRelease = mutableListOf<Any>()
    private fun label(node: Any): String = when (node) { is ProductionRole -> node.name; is ContainerScope -> "part '${node.name}'"; else -> "finalJar" }
    private fun enter(node: Any) {
        check(node !in visitingRelease) { "${project.path}: release/runtime cycle: ${(visitingRelease + node).joinToString(" -> ", transform = ::label)}" }
        visitingRelease.add(node)
    }
    fun releaseVisit(role: ProductionRole): Set<ProductionRole> {
        development.requireRelease(role.target, visitingRelease.joinToString(" -> ", transform = ::label).ifEmpty { "release" })
        enter(role)
        if (role !in releaseOrder) {
            val configuration = role.compilation.includes()
            val dependencies = mutableListOf<Any>(configuration)
            val members = linkedSetOf(role)
            val files = configuration.incoming.artifacts.artifacts.map { it.file } +
                role.compilation.packaged().get().includedJarInfo.get().map { it.file.get().asFile }
            files.distinct().forEach { file ->
                members.addAll(visitFile(file))
                outputs[file].orEmpty().forEach { child ->
                    dependencies.add(if (child.compilation.packaged().get().archiveFile.get().asFile == file) child.compilation.packaged() else child.compilation.raw())
                }
            }
            releaseDependencies[role] = dependencies
            releaseMembers[role] = members
            releaseOrder.add(role)
        }
        visitingRelease.removeAt(visitingRelease.lastIndex)
        return releaseMembers.getValue(role)
    }
    private fun partVisit(part: ContainerScope): Set<ProductionRole> {
        enter(part)
        val selected = partRoles.getOrPut(part) {
            val files = project.files(part.releaseInputs).files + part.include.get().incoming.artifacts.artifactFiles.files
            files.flatMap { visitFile(it) }.toSet()
        }
        visitingRelease.removeAt(visitingRelease.lastIndex)
        return selected
    }
    private fun visitFile(file: File): Set<ProductionRole> {
        val matches = outputs[file].orEmpty()
        require(matches.size <= 1) { "${project.path}: release input '$file' matches multiple native roles" }
        return when {
            matches.isNotEmpty() -> releaseVisit(matches.single())
            file in partOutputs -> partVisit(partOutputs.getValue(file))
            file == finalFile -> {
                enter("finalJar")
                val selected = packaging!!.finalParts.flatMap { partVisit(it) }.toSet()
                visitingRelease.removeAt(visitingRelease.lastIndex)
                selected
            }
            else -> emptySet()
        }
    }

    fun resolve(roots: Collection<ProductionRole>) {
        parts.forEach { partVisit(it) }
        roots.forEach { releaseVisit(it) }
        // Non-packaged native release targets are also forbidden from depending on a development row.
        if (!development.isEmpty) roles.filterNot { development.contains(it.target) }.forEach { releaseVisit(it) }
    }
}
