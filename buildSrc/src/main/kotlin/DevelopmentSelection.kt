package cloche.standard

import earth.terrarium.cloche.api.attributes.ModDistribution
import earth.terrarium.cloche.api.target.MinecraftTarget
import net.msrandom.minecraftcodev.core.utils.isUnobfuscatedVersion
import org.gradle.api.Project

internal class DevelopmentSelection(private val project: Project, private val graph: PackagingGraph) {
    private val partRoles get() = graph.partRoles

    private fun sharesOutput(part: ContainerScope): Boolean =
        !part.requiresSeparateDev() &&
        partRoles.getValue(part).let { members -> members.isNotEmpty() && members.all { isUnobfuscatedVersion(it.target.minecraftVersion.get()) } } &&
        part.includedParts.all(::sharesOutput)

    fun connect() {
        graph.parts.forEach { it.connectDev(sharesOutput(it)) }
    }

    fun compatible(consumer: MinecraftTarget, selected: List<ContainerScope>) {
        val matching = selected.filter { it.loader.name == consumer.loaderName }
        require(matching.isNotEmpty()) { "${project.path}: development target '${consumer.name}' loader ${consumer.loaderName} is incompatible with ${selected.map { it.loader }}" }
        val runtime = NativeProducerAccess.runtime(consumer)
        matching.forEach { part ->
            val inputs = partRoles.getValue(part).filter { it.target.loaderName == consumer.loaderName }
            val mc = consumer.minecraftVersion.get()
            val range = part.compatibility
            val declared = part.developmentVersions
            if (declared.isNotEmpty()) {
                val produced = inputs.map { it.target.minecraftVersion.get() }.toSet()
                require(mc in declared && produced.containsAll(declared)) {
                    "${project.path}: development target '${consumer.name}' MC $mc cannot consume '${part.name}': declared $declared, produced $produced"
                }
            }
            if (range != null) {
                val version = org.gradle.util.internal.VersionNumber.parse(mc)
                val start = version.compareTo(org.gradle.util.internal.VersionNumber.parse(range.start))
                val end = version.compareTo(org.gradle.util.internal.VersionNumber.parse(range.end))
                require((start > 0 || start == 0 && range.startInclusive) && (end < 0 || end == 0 && !range.endExclusive)) {
                    "${project.path}: development target '${consumer.name}' MC $mc is incompatible with part '${part.name}' $range"
                }
            } else if (declared.isEmpty()) require(inputs.all { it.target.minecraftVersion.get() == mc }) {
                "${project.path}: development target '${consumer.name}' MC $mc is incompatible with part '${part.name}': ${inputs.map { it.target.minecraftVersion.get() }}"
            }
            require(inputs.all { it.compilation.side() == ModDistribution.common || it.compilation.side() == runtime.side() }) {
                "${project.path}: development target '${consumer.name}' side ${runtime.side()} is incompatible with part '${part.name}' ${inputs.map { it.compilation.side() }}"
            }
        }
    }
}
