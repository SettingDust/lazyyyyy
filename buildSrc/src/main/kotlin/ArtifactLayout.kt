package cloche.standard

import org.gradle.api.Project
import org.gradle.kotlin.dsl.*

/** Use declared edges before reading archiveFile: resolving a file can freeze its destination. */
internal fun Project.assignArtifactLayout(packaging: PackagingScope?, roles: List<ProductionRole>, development: DevelopmentRoles) {
    if (packaging?.finalOutput == null) return
    val merged = linkedSetOf<ContainerScope>()
    fun collect(part: ContainerScope) {
        if (merged.add(part)) part.includedParts.forEach(::collect)
    }
    packaging.finalParts.forEach(::collect)
    val targets = merged.flatMap { it.memberTargets }.toSet()
    val native = roles.filter { it.target in targets && !development.isPublished(it.target) }
        .flatMap { listOf(it.compilation.raw(), it.compilation.packaged()) }
    val libs = layout.buildDirectory.dir("libs")
    val intermediate = libs.map { it.dir("intermediates") }
    (native + merged.map { it.includeJarTask }).distinctBy { it.name }.forEach { task ->
        task.configure {
            if (destinationDirectory.orNull == libs.get()) destinationDirectory.set(intermediate)
        }
    }
}
