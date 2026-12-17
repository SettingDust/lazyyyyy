package lazyyyyy

import cloche.standard.*
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.target.*
import net.msrandom.minecraftcodev.runs.task.WriteClasspathFile
import org.gradle.api.Project
import org.gradle.kotlin.dsl.*

/** Run against the packaged loader part, not the compilation stubs. */
fun Project.configureClient(runTarget: MinecraftTarget, row: Row, mods: ModDependencies, kotlinVersion: String) {
    val loader = row.loader
    val modernNeo = loader == MinecraftModLoader.neoforge && row.preloadingPlatform != "neoforge-modlauncher"
    runTarget.runs { client {
        jvmArguments("-Dmixin.debug.verbose=true", "-Dmixin.debug.export=true", "-Dclasstransform.dumpClasses=true")
        if (runTarget is ForgeLikeTarget) env("MOD_CLASSES", "")
    } }
    runTarget.developmentTarget(project) { runtimePart(loader.name) }
    if (runTarget is FabricTarget) {
        runTarget.dependencies { modRuntimeOnly.add(mods.preloading(runTarget)) }
    }
    if (runTarget is ForgeLikeTarget) {
        val preload = mods.preloading(runTarget).apply { isTransitive = false }
        if (modernNeo) {
            runTarget.dependencies { runtimeOnly.add(preload) }
        } else runTarget.legacyClasspath.add(preload)
        val languageProvider = mods.klf.resolve(runTarget, project)
        if (loader == MinecraftModLoader.forge) {
            // Discover KLF alongside JavaFML, not in the earlier bootstrap layer.
            runTarget.dependencies { runtimeOnly.add(languageProvider) { isTransitive = false } }
            val runtime = configurations.named(runTarget.sourceSet.runtimeClasspathConfigurationName)
            tasks.withType<WriteClasspathFile>().matching { it.name == "writeVersionForge201LegacyClasspath" }.configureEach {
                // Both paths must use the same transformed fmlloader. Forge also matches
                // the first forge-* JAR as Minecraft, so client-extra must follow it.
                val original = project.files(classpath.from.toList())
                classpath.setFrom(
                    original.filter { !it.name.startsWith("fmlloader-") && !it.name.endsWith("-client-extra.jar") },
                    project.files(runtime).filter { it.name.startsWith("fmlloader-") },
                    original.filter { it.name.endsWith("-client-extra.jar") },
                )
            }
        } else if (modernNeo) {
            // The development launcher loads stdlib before KLF’s nested libraries.
            val reflect = "org.jetbrains.kotlin:kotlin-reflect:$kotlinVersion"
            runTarget.dependencies {
                runtimeOnly.add(languageProvider) { isTransitive = false }
                runtimeOnly.add(reflect) { isTransitive = false }
            }
        } else runTarget.legacyClasspath.add(languageProvider)
    }
}
