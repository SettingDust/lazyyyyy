package cloche.standard

import earth.terrarium.cloche.ClocheExtension
import earth.terrarium.cloche.util.fromJars
import earth.terrarium.cloche.api.attributes.CompilationAttributes
import earth.terrarium.cloche.api.attributes.ModDistribution
import earth.terrarium.cloche.api.target.MinecraftTarget
import earth.terrarium.cloche.api.target.FabricTarget
import net.msrandom.minecraftcodev.core.utils.isUnobfuscatedVersion
import net.msrandom.minecraftcodev.fabric.task.JarInJar
import net.msrandom.minecraftcodev.forge.task.JarJar
import net.msrandom.minecraftcodev.includes.IncludedJarInfo
import net.msrandom.minecraftcodev.includes.IncludesJar
import org.gradle.api.Project
import org.gradle.api.file.RegularFile
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.*
import org.gradle.kotlin.dsl.support.serviceOf
import java.util.IdentityHashMap

/** Private packaging inputs; never changes a native outgoing artifact or include entry. */
internal class NamedProducers(private val project: Project) {
    private val cloche = project.extensions.getByType<ClocheExtension>()
    private class Request(val target: MinecraftTarget, val mainOnly: Boolean, val output: RegularFileProperty)
    private class Pairing(
        val info: IncludedJarInfo, val named: Provider<RegularFile>,
        val minecraft: String, val loader: String, val side: ModDistribution,
    )
    private val targets = IdentityHashMap<MinecraftTarget, MutableList<ProductionRole>>()
    private val requests = mutableListOf<Request>()
    private val releaseRequests = mutableListOf<Request>()
    private val pairings = mutableListOf<Pairing>()
    private var connected = false

    init {
        NativeProducerAccess.observe(cloche, ::register)
        NativeProducerAccess.discover(cloche, ::register)
        // Enqueue behind native target callbacks, including those installed by the build script.
        project.afterEvaluate { project.afterEvaluate { connect() } }
    }

    private fun register(target: MinecraftTarget) {
        if (targets.containsKey(target)) return
        val roles = mutableListOf<ProductionRole>()
        targets[target] = roles
        NativeProducerAccess.production(target) {
            val compilation = this
            if (roles.none { it.compilation.sourceSet() === compilation.sourceSet() }) {
                roles.add(ProductionRole(target, compilation))
            }
        }
    }

    fun target(reference: Any): MinecraftTarget {
        val value = if (reference is String) {
            cloche.targets.findByName(reference) ?: targets.keys.singleOrNull { it.name == reference }
        } else reference
        require(value is MinecraftTarget) {
            "${project.path}: named producer reference '$reference' must select an existing MinecraftTarget; found ${value?.javaClass?.simpleName ?: "unknown name"}"
        }
        require(NativeProducerAccess.project(value) === project) {
            "${project.path}: named producer target '${value.name}' (${value.javaClass.simpleName}) belongs to Project ${NativeProducerAccess.project(value).path}; use an explicit complete named pairing for cross-Project input"
        }
        register(value)
        return value
    }

    fun named(reference: Any, mainOnly: Boolean = false): Provider<RegularFile> {
        check(!connected) { "${project.path}: named producer inputs must be declared before packaging edges are connected" }
        val selected = target(reference)
        requests.firstOrNull { it.target === selected && it.mainOnly == mainOnly }?.let { return it.output }
        val output = project.objects.fileProperty()
        requests.add(Request(selected, mainOnly, output))
        return output
    }

    /** Keep the native archive; repair only production ordering for packaging's requested release closure. */
    fun release(reference: Any, mainOnly: Boolean = false): Provider<RegularFile> {
        check(!connected) { "${project.path}: release inputs must be declared before packaging edges are connected" }
        val selected = target(reference)
        releaseRequests.firstOrNull { it.target === selected && it.mainOnly == mainOnly }?.let { return it.output }
        return project.objects.fileProperty().also { releaseRequests.add(Request(selected, mainOnly, it)) }
    }

    /** Explicit external/opaque input: identity, applicability, complete closure and task-bearing provider. */
    fun pair(
        release: IncludedJarInfo, named: Provider<RegularFile>,
        minecraft: String, loader: String, side: ModDistribution, includesComplete: Boolean,
    ) {
        check(!connected) { "${project.path}: explicit named pairings must precede packaging connection" }
        require(includesComplete && minecraft.isNotBlank() && loader.isNotBlank()) {
            "${project.path}: explicit named pairing requires a complete include closure and MC/loader/side applicability"
        }
        pairings.add(Pairing(release, named, minecraft, loader, side))
    }

    fun includeTarget(consumer: TaskProvider<out IncludesJar>, reference: Any) {
        val selected = target(reference)
        val file = named(selected)
        val info = project.objects.newInstance<IncludedJarInfo>()
        // Native metadata identity, including Gradle's implicit main capability; never a producer lookup key.
        val identity = project.provider {
            val capabilities = project.configurations.getByName(selected.sourceSet.runtimeElementsConfigurationName).outgoing.capabilities
            if (capabilities.isEmpty()) {
                Triple(project.group.toString(), project.name, project.version.toString())
            } else {
                val capability = capabilities.firstOrNull { it.name != project.name } ?: capabilities.single()
                Triple(capability.group, capability.name, requireNotNull(capability.version))
            }
        }
        info.group.set(identity.map { it.first })
        info.moduleName.set(identity.map { it.second })
        info.artifactVersion.set(identity.map { it.third })
        info.versionRange.set(info.artifactVersion.map { "[$it,)" })
        info.file.set(file)
        consumer.configure { includedJarInfo.add(info) }
    }

    private fun connect() {
        NativeProducerAccess.discover(cloche, ::register)
        val development = project.standardPackaging.development
        val packaging = project.standardPackaging.scope
        if (requests.isEmpty() && releaseRequests.isEmpty() && development.isEmpty && packaging == null) {
            connected = true
            development.finish { _, _ -> }
            return
        }
        val roles = targets.values.flatten()
        project.assignArtifactLayout(packaging, roles, development)
        val explicit = pairings.associateBy { it.info.file.get().asFile }
        require(explicit.size == pairings.size) { "${project.path}: multiple complete named pairings select the same release artifact" }
        fun select(request: Request): ProductionRole {
            val available = targets.getValue(request.target)
            if (request.mainOnly) return available.single { it.compilation.sourceSet() === request.target.sourceSet }
            val file = request.target.finalJar.get().archiveFile.get().asFile
            return available.singleOrNull { it.compilation.packaged().get().archiveFile.get().asFile == file }
                ?: error("${project.path}: target '${request.target.name}' finalJar is not a registered native production role; provide an explicit complete named input")
        }
        val releaseRoots = releaseRequests.associateWith(::select)
        releaseRoots.forEach { (request, role) -> request.output.set(role.release) }
        val graph = PackagingGraph(project, packaging, development, roles)
        graph.resolve(releaseRoots.values)
        val outputs = graph.outputs
        fun edges(role: ProductionRole): List<NamedEdge> {
            role.edges?.let { return it }
            val configuration = role.compilation.includes()
            check(!configuration.isTransitive) { "${project.path}: ${role.name} native include resolution must be non-transitive" }
            val artifacts = configuration.incoming.artifacts.artifacts
            val owner = configuration.incoming.resolutionResult.rootComponent.get().id
            val nativeInfo = role.compilation.packaged().get().includedJarInfo.get()
            val result = artifacts.map { artifact ->
                val local = if (artifact.id.componentIdentifier == owner) outputs[artifact.file].orEmpty() else emptySet()
                require(local.size <= 1) { "${project.path}: ${role.name} -> ${artifact.id} matches multiple native roles: ${local.map { it.name }}" }
                val child = local.singleOrNull()
                val pair = explicit[artifact.file]
                val info = nativeInfo.singleOrNull { it.file.get().asFile == artifact.file } ?: pair?.info
                    ?: error("${project.path}: ${role.name} -> ${artifact.id} has no native include identity; supply an explicit complete named pairing with IncludedJarInfo")
                if (child != null) NamedEdge(info, child, null) else {
                    requireNotNull(pair) {
                        "${project.path}: ${role.name} -> ${artifact.id} (${artifact.file}) has no registered local native producer; supply an explicit complete named pairing (MC/loader/side, include closure and production dependencies)"
                    }
                    val side = configuration.attributes.getAttribute(CompilationAttributes.DISTRIBUTION)
                    require(pair.minecraft == role.target.minecraftVersion.get() && pair.loader == role.target.loaderName &&
                        (pair.side == ModDistribution.common || pair.side == side)) {
                        "${project.path}: ${role.name} -> ${artifact.id} named pairing is incompatible: ${pair.minecraft}/${pair.loader}/${pair.side}, consumer ${role.target.minecraftVersion.get()}/${role.target.loaderName}/$side"
                    }
                    NamedEdge(info, null, pair.named)
                }
            }
            // Custom IncludedJarInfo entries have no resolution artifact; they still require explicit pairing.
            val selectedFiles = artifacts.map { it.file }.toSet()
            val extra = nativeInfo.filter { it.file.get().asFile !in selectedFiles }.map { info ->
                val pair = explicit[info.file.get().asFile]
                    ?: error("${project.path}: ${role.name} -> ${info.file.get().asFile} is an opaque include; supply an explicit complete named pairing")
                require(pair.minecraft == role.target.minecraftVersion.get() && pair.loader == role.target.loaderName &&
                    (pair.side == ModDistribution.common || pair.side == configuration.attributes.getAttribute(CompilationAttributes.DISTRIBUTION))) {
                    "${project.path}: ${role.name} opaque named pairing has incompatible MC/loader/side"
                }
                NamedEdge(info, null, pair.named)
            }
            return (result + extra).also { role.edges = it }
        }
        val ordered = linkedSetOf<ProductionRole>()
        val visiting = mutableListOf<ProductionRole>()
        fun visit(role: ProductionRole) {
            if (role in ordered) return
            if (isUnobfuscatedVersion(role.target.minecraftVersion.get())) {
                graph.releaseVisit(role)
                role.full = role.release
                ordered.add(role)
                return
            }
            check(role !in visiting) {
                "${project.path}: complete named include cycle: ${(visiting + role).joinToString(" -> ") { it.name }}"
            }
            visiting.add(role)
            edges(role).mapNotNull { it.role }.forEach(::visit)
            visiting.removeAt(visiting.lastIndex)
            ordered.add(role)
        }
        val selection = DevelopmentSelection(project, graph)
        selection.connect()
        val roots = requests.associateWith(::select)
        roots.values.forEach(::visit)
        development.finish(selection::compatible)
        // Both closures are checked before connecting any task edges; native artifacts and entries stay intact.
        graph.releaseOrder.forEach { role ->
            role.compilation.packaged().configure { dependsOn(graph.releaseDependencies.getValue(role)) }
        }
        ordered.forEach { role ->
            if (isUnobfuscatedVersion(role.target.minecraftVersion.get())) return@forEach
            val raw = role.compilation.raw().flatMap { it.archiveFile }
            val children = role.edges.orEmpty()
            role.full = if (children.isEmpty()) raw else {
                val taskType = if (role.target is FabricTarget) JarInJar::class.java else JarJar::class.java
                project.tasks.register("${role.name}CompleteNamedJar", taskType) {
                    archiveClassifier.set("${role.name}-complete-named")
                    destinationDirectory.set(project.layout.buildDirectory.dir("libs/private-named"))
                    input.set(raw)
                    manifest.fromJars(project.serviceOf(), raw)
                    children.forEach { edge ->
                        includedJarInfo.add(project.objects.newInstance<IncludedJarInfo>().apply {
                            group.set(edge.info.group)
                            moduleName.set(edge.info.moduleName)
                            artifactVersion.set(edge.info.artifactVersion)
                            versionRange.set(edge.info.versionRange)
                            file.set(edge.role?.full ?: edge.external!!)
                        })
                    }
                }.flatMap { it.archiveFile }
            }
        }
        roots.forEach { (request, role) -> request.output.set(role.full) }
        connected = true
    }
}

internal val Project.namedProducers: NamedProducers get() = standardPackaging.namedProducers
