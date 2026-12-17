// Adapted from settingdust/cloche-template; Apache-2.0. See buildSrc/LICENSE.
package cloche.standard

import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import earth.terrarium.cloche.api.attributes.*
import earth.terrarium.cloche.util.fromJars
import net.msrandom.minecraftcodev.fabric.task.JarInJar
import net.msrandom.minecraftcodev.forge.task.JarJar
import net.msrandom.minecraftcodev.includes.IncludedJarInfo
import net.msrandom.minecraftcodev.includes.IncludesJar
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.ModuleDependency
import org.gradle.api.artifacts.type.ArtifactTypeDefinition
import org.gradle.api.attributes.*
import org.gradle.api.file.CopySpec
import org.gradle.api.file.FileTreeElement
import org.gradle.api.specs.Spec
import org.gradle.api.file.RegularFile
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.*
import org.gradle.kotlin.dsl.support.serviceOf

/** A part selects its development producer after native inputs have been connected. */
class ContainerScope internal constructor(
    internal val project: Project,
    val name: String,
    val loader: MinecraftModLoader,
    val devEnabled: Boolean,
) {
    init { project.pluginManager.apply("com.gradleup.shadow") }
    internal val releaseInputs = mutableListOf<Any>()
    internal var compatibility: MinecraftRange? = null
    internal val developmentVersions = mutableSetOf<String>()

    /** A project-owned dispatching container may carry members for several exact game versions. */
    fun developmentMinecraftVersions(vararg versions: String) {
        require(devEnabled && versions.isNotEmpty() && versions.none { it.isBlank() }) {
            "${project.path}: part '$name' requires dev packaging and explicit Minecraft versions"
        }
        developmentVersions.addAll(versions)
    }

    val capabilitySuffix = "packaging-$name"
    val include = configuration("${name}Include", false)
    val includeDev = if (devEnabled) configuration("${name}IncludeDev", true) else null
    val jarTask = contentTask("${name}ContentJar", false)
    private val devOutput = if (devEnabled) project.objects.fileProperty() else null
    private val devActions = mutableListOf<() -> Unit>()
    private var devConnected = false
    private var sharedOutput = false
    internal val includedParts = mutableListOf<ContainerScope>()
    internal val memberTargets = linkedSetOf<earth.terrarium.cloche.api.target.MinecraftTarget>()
    private var separateContent = false
    internal fun requiresSeparateDev() = devEnabled &&
        (separateContent || includeDev!!.get().allDependencies.isNotEmpty())
    var devJarTask: TaskProvider<ShadowJar>? = null
        private set
    val includeJarTask = packageTask("${name}IncludeJar", false, jarTask, include)
    var includeDevJarTask: TaskProvider<out IncludesJar>? = null
        private set
    val release: Provider<RegularFile> = includeJarTask.flatMap { it.archiveFile }
    val dev: Provider<RegularFile>? get() = if (sharedOutput) release else devOutput

    internal fun connectDev(unobfuscated: Boolean) {
        if (!devEnabled || devConnected) return
        sharedOutput = unobfuscated
        if (sharedOutput) {
            devJarTask = jarTask
            includeDevJarTask = includeJarTask
            devOutput!!.set(release)
        } else {
            devJarTask = contentTask("${name}DevContentJar", true)
            includeDevJarTask = packageTask("${name}IncludeDevJar", true, devJarTask!!, includeDev!!)
            devOutput!!.set(includeDevJarTask!!.flatMap { it.archiveFile })
            devActions.forEach { it() }
        }
        devActions.clear()
        devConnected = true
        project.tasks.named("assemble") { dependsOn(includeDevJarTask!!) }
    }

    private fun configureDev(action: () -> Unit) {
        if (!devEnabled || sharedOutput) return
        if (devConnected) action() else devActions.add(action)
    }

    init {
        runtimeVariant(false)
        if (devEnabled) runtimeVariant(true)
        project.tasks.named("assemble") { dependsOn(includeJarTask) }
        project.afterEvaluate { project.afterEvaluate {
            if (devEnabled && !sharedOutput) {
                require(include.get().allDependencies.size == includeDev!!.get().allDependencies.size) {
                    "${project.path}: part '$name' needs explicit release/dev include pairs (include/includeDev); no release fallback"
                }
            }
        } }
    }

    private fun configuration(name: String, dev: Boolean) = project.configurations.register(name) {
        isCanBeResolved = true
        isCanBeConsumed = false
        isTransitive = false
        attributes {
            attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, ArtifactTypeDefinition.JAR_TYPE)
            ClocheAbi.packagingAttributes(this, dev, true)
            attribute(IncludeTransformationStateAttribute.ATTRIBUTE, IncludeTransformationStateAttribute.None)
        }
    }

    private fun contentTask(taskName: String, dev: Boolean) = project.tasks.register<ShadowJar>(taskName) {
        group = "build"
        archiveClassifier.set("$name-content" + if (dev) "-dev" else "")
        destinationDirectory.set(project.layout.buildDirectory.dir("libs/intermediates"))
        checkedMerge()
    }

    private fun packageTask(taskName: String, dev: Boolean, content: TaskProvider<ShadowJar>, configuration: Provider<Configuration>): TaskProvider<out IncludesJar> {
        val type = if (loader == MinecraftModLoader.fabric) JarInJar::class.java else JarJar::class.java
        return project.tasks.register(taskName, type) {
            group = "build"
            archiveClassifier.set(this@ContainerScope.name + if (dev) "-dev" else "")
            if (dev) destinationDirectory.set(project.layout.buildDirectory.dir("libs/intermediates"))
            input.set(content.flatMap { it.archiveFile })
            manifest.fromJars(project.serviceOf(), input)
            fromResolutionResults(configuration)
            dependsOn(configuration)
        }
    }

    private fun runtimeVariant(dev: Boolean) {
        project.configurations.register(name + if (dev) "DevRuntimeElements" else "RuntimeElements") {
            isCanBeResolved = false
            isCanBeConsumed = true
            attributes {
                attribute(Usage.USAGE_ATTRIBUTE, project.objects.named(Usage.JAVA_RUNTIME))
                attribute(Category.CATEGORY_ATTRIBUTE, project.objects.named(Category.LIBRARY))
                attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, project.objects.named(LibraryElements.JAR))
                attribute(TargetAttributes.MOD_LOADER, loader)
                ClocheAbi.packagingAttributes(this, dev, true)
                attribute(IncludeTransformationStateAttribute.ATTRIBUTE, IncludeTransformationStateAttribute.None)
            }
            outgoing.artifact(if (dev) devOutput!! else release)
            outgoing.capability("${project.group}:${project.name}-$capabilitySuffix${if (dev) "-dev" else ""}:${project.version}")
        }
    }

    /** Executed on each content task, so transformers must be created inside this callback. */
    fun contents(configure: ShadowJar.() -> Unit) {
        jarTask.configure(configure)
        configureDev { devJarTask!!.configure(configure) }
    }
    fun releaseContents(configure: ShadowJar.() -> Unit) {
        separateContent = true
        jarTask.configure(configure)
    }
    fun devContents(configure: ShadowJar.() -> Unit) {
        separateContent = true
        configureDev { devJarTask!!.configure(configure) }
    }

    internal var ownership: Pair<SharedClasses, Any>? = null

    internal fun provide(group: SharedClasses, target: Any) {
        ownership = group to target
        fun supply(task: ShadowJar, input: Provider<RegularFile>) {
            task.inputs.property("sharedSources", group.sources)
            task.from(project.zipTree(input)) { include(Spec<FileTreeElement>(group::matches)) }
        }
        val releaseInput = project.namedProducers.release(target)
        val devInput = if (devEnabled) project.namedProducers.named(target) else null
        fun verify(task: TaskProvider<out IncludesJar>, input: Provider<RegularFile>) {
            task.configure {
                inputs.file(input).withPropertyName("sharedProvider")
                inputs.property("sharedSources", group.sources)
                doLast { checkDeliveredClasses(archiveFile.get().asFile, input.get().asFile, group) }
            }
        }
        jarTask.configure { supply(this, releaseInput) }
        verify(includeJarTask, releaseInput)
        configureDev { verify(includeDevJarTask!!, requireNotNull(devInput)) }
        configureDev { devJarTask!!.configure { supply(this, requireNotNull(devInput)) } }
    }

    // Keep native targets and standalone parts intact: only trim the copies nested here.
    private fun nested(input: Provider<RegularFile>, index: Int, dev: Boolean): Provider<RegularFile> {
        val (group, target) = ownership ?: return input
        val owner = if (dev) project.namedProducers.named(target) else project.namedProducers.release(target)
        val suffix = if (dev) "Dev" else "Release"
        val id = "${name}Nested$index$suffix"
        val tree = project.zipTree(input)
        val dir = project.layout.buildDirectory.dir("packaging/$id")
        return project.tasks.register<org.gradle.api.tasks.bundling.Zip>(id) {
            archiveFileName.set(input.map { it.asFile.name })
            destinationDirectory.set(dir)
            inputs.file(owner)
            inputs.property("sharedSources", group.sources)
            from(tree) { exclude(Spec<FileTreeElement>(group::matches)) }
            doFirst { checkSharedClasses(owner.get().asFile, input.get().asFile, group) }
        }.flatMap { it.archiveFile }
    }

    fun includeTarget(reference: Any, trimShared: Boolean = true) {
        val target = project.namedProducers.target(reference)
        memberTargets.add(target)
        val release = project.namedProducers.release(target)
        val dev = if (devEnabled) project.namedProducers.named(target) else null
        val identity = project.provider {
            val caps = project.configurations.getByName(target.sourceSet.runtimeElementsConfigurationName).outgoing.capabilities
            val cap = caps.firstOrNull { it.name != project.name } ?: caps.singleOrNull()
            Triple(cap?.group ?: project.group.toString(), cap?.name ?: project.name, cap?.version ?: project.version.toString())
        }
        includePair(identity.map { it.first }, identity.map { it.second }, identity.map { it.third }, release, dev, trimShared = trimShared)
    }

    fun embedTarget(reference: Any, files: CopySpec.() -> Unit = {}) {
        val target = project.namedProducers.target(reference)
        memberTargets.add(target)
        val release = project.namedProducers.release(target)
        val dev = if (devEnabled) project.namedProducers.named(target) else null
        embedPair(target.name, release, dev, files)
        jarTask.configure { manifest.fromJars(project.serviceOf(), release) }
        configureDev { devJarTask!!.configure { manifest.fromJars(project.serviceOf(), dev!!) } }
    }

    fun include(group: String, module: String, version: String, release: Provider<RegularFile>, dev: Provider<RegularFile>? = null) {
        require(group.isNotBlank() && module.isNotBlank() && version.isNotBlank()) { "${project.path}: part '$name' include requires group/module/version" }
        if (release !== dev) separateContent = true
        includePair(project.provider { group }, project.provider { module }, project.provider { version }, release, dev, project.provider { "[$version]" }, trimShared = false)
    }

    private fun includePair(group: Provider<String>, module: Provider<String>, version: Provider<String>, release: Provider<RegularFile>, dev: Provider<RegularFile>?, range: Provider<String> = version.map { "[$it,)" }, trimShared: Boolean = true) {
        require(!devEnabled || dev != null) { "${project.path}: part '$name' include is missing its dev input" }
        releaseInputs.add(release)
        fun info(file: Provider<RegularFile>) = project.objects.newInstance<IncludedJarInfo>().apply {
            this.group.set(group); moduleName.set(module); artifactVersion.set(version)
            versionRange.set(range); this.file.set(file)
        }
        val index = releaseInputs.size
        val nestedRelease = if (trimShared) nested(release, index, false) else release
        val nestedDev = if (trimShared && devEnabled && ownership != null) nested(dev!!, index, true) else dev
        includeJarTask.configure { includedJarInfo.add(info(nestedRelease)) }
        configureDev { includeDevJarTask!!.configure { includedJarInfo.add(info(nestedDev!!)) } }
    }
    fun includePart(part: ContainerScope, trimShared: Boolean = true) =
        includePart(part, project.group.toString(), "${project.name}-${part.name}", project.version.toString(), trimShared)


    fun includePart(part: ContainerScope, group: String, module: String, version: String, trimShared: Boolean = true) {
        require(part.project === project && part !== this) { "${project.path}: part '$name' must include a different local part" }
        require(group.isNotBlank() && module.isNotBlank() && version.isNotBlank()) { "${project.path}: part '$name' include requires group/module/version" }
        includedParts.add(part)
        includePair(project.provider { group }, project.provider { module }, project.provider { version }, part.release, part.dev, project.provider { "[$version]" }, trimShared)
    }

    fun embed(name: String, release: Any, dev: Any? = null, files: CopySpec.() -> Unit = {}) {
        if (release !== dev) separateContent = true
        embedPair(name, release, dev, files)
    }

    private fun embedPair(name: String, release: Any, dev: Any?, files: CopySpec.() -> Unit) {
        require(!devEnabled || dev != null) { "${project.path}: part '${this.name}' embed '$name' is missing its dev input" }
        releaseInputs.add(release)
        fun wire(task: TaskProvider<ShadowJar>, input: Any) {
            val inputs = project.files(input)
            task.configure {
                dependsOn(inputs)
                from(inputs.elements.map { entries -> entries.map { project.zipTree(it.asFile) } }) { files() }
            }
        }
        wire(jarTask, release)
        configureDev { wire(devJarTask!!, dev!!) }
    }

    fun embedShared(name: String, input: Any, files: CopySpec.() -> Unit = {}) = embed(name, input, input, files)

    inner class DependenciesScope {
        private fun add(configuration: Provider<Configuration>, notation: Any, configure: ModuleDependency.() -> Unit): Dependency? {
            val dependency = project.dependencies.add(configuration.get().name, notation)
            if (dependency is ModuleDependency) dependency.configure()
            return dependency
        }
        fun include(notation: Any, configure: ModuleDependency.() -> Unit = {}): Dependency? = add(this@ContainerScope.include, notation, configure)
        fun includeDev(notation: Any, configure: ModuleDependency.() -> Unit = {}): Dependency? =
            this@ContainerScope.includeDev?.let { add(it, notation, configure) }
    }
    fun dependencies(configure: DependenciesScope.() -> Unit) { DependenciesScope().configure() }
}
