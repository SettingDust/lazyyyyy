@file:Suppress("UnstableApiUsage")

import cloche.standard.*
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import lazyyyyy.*
import java.time.Duration
import earth.terrarium.cloche.api.metadata.CommonMetadata
import earth.terrarium.cloche.api.target.*
import earth.terrarium.cloche.api.target.compilation.Compilation
import earth.terrarium.cloche.util.target
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

plugins {
    id("cloche.standard")
    kotlin("jvm")
    kotlin("plugin.serialization")
}

// Build logic follows Gradle's embedded Kotlin; shipped code targets the loader runtimes.
kotlin.coreLibrariesVersion = "2.5.0"
kotlin.compilerOptions {
    languageVersion.set(KotlinVersion.KOTLIN_2_5)
    apiVersion.set(KotlinVersion.KOTLIN_2_5)
    freeCompilerArgs.add("-Xname-based-destructuring=only-syntax")
}

val modId = providers.gradleProperty("id").get()
val rootOwner = project
group = "settingdust.lazyyyyy"
base { archivesName.set(providers.gradleProperty("archive_name")) }

repositories {
    exclusiveContent {
        forRepository { maven("https://www.cursemaven.com") }
        filter { includeModule("curse.maven", "warium-ce-1708102") }
    }
    maven("https://ldtteam.jfrog.io/artifactory/modding/") {
        content { includeModule("com.ldtteam", "structurize") }
    }
    maven("https://maven.fzzyhmstrs.me/") { content { includeGroup("me.fzzyhmstrs") } }
    maven("https://maven.bawnorton.com/releases/") { content { includeGroup("com.github.bawnorton.mixinsquared") } }
    maven("https://maven.lenni0451.net/snapshots/") { content { includeGroupAndSubgroups("net.lenni0451") } }
}

val mods = ModDependencies(project, multiversionDependencies)

fun Compilation.bytecode(level: Int) {
    val sources = sourceSet
    tasks.named<JavaCompile>(sources.compileJavaTaskName) { options.release.set(level) }
    tasks.named<KotlinJvmCompile>(sources.getCompileTaskName("kotlin")) {
        compilerOptions.jvmTarget.set(JvmTarget.fromTarget(level.toString()))
    }
}

cloche {
    metadata {
        modId.set(project.providers.gradleProperty("id"))
        name.set(project.providers.gradleProperty("name"))
        description.set(project.providers.gradleProperty("description"))
        license.set("Apache License 2.0")
        icon.set("assets/${project.providers.gradleProperty("id").get()}/icon.png")
        sources.set(project.providers.gradleProperty("source"))
        issues.set(project.providers.gradleProperty("source").map { "$it/issues" })
        author(project.providers.gradleProperty("author").get())
    }
    common {}

    fun MinecraftTarget.configureRow(mc: String) {
        minecraftVersion.set(mc)
        // Fabric previews require mapped refmaps (older games) or a missing mappings ZIP (26.1).
        // NeoForge previews try to apply its mixin package-info as a mixin class.
        // This only disables the build-time preview; packaged mixin configs remain enabled.
        if (this is NeoforgeTarget || this is FabricTarget) mixinPreapplication.set(false)
        val resolved = mods.loaderPlatform.resolve(this, rootOwner).version!!
        loaderVersion.set(if (this is ForgeTarget) resolved.removePrefix("$mc-") else resolved)
        val game = rows.getValue(multiversionLoader() to mc).game
        game.parchment?.let { version ->
            mappings {
                official()
                parchment(version)
            }
        }
        bytecode(game.javaRelease)
        metadata.dependency {
            modId.set("minecraft")
            type.set(CommonMetadata.Dependency.Type.Required)
            version {
                start.set(game.lower)
                end.set(game.upper)
                startInclusive.set(true)
                endExclusive.set(game.lower != game.upper)
            }
        }
        if (this is FabricTarget) {
            includedClient()
            fabricApi(project, mods.fabricApiSpec.resolve(this, project).version!!)
            languageSupport(project, kotlinRuntime = "net.fabricmc:fabric-language-kotlin:1.14.4+kotlin.2.5.0")
        }
    }

    fun ForgeLikeTarget.klfMetadata() {
        metadata {
            modLoader.set("klf")
            loaderVersion("1")
            dependency {
                modId.set("preloading_tricks")
                type.set(CommonMetadata.Dependency.Type.Required)
                // JarJar must filter the other platform before selecting nested libraries.
                version {
                    start.set("4.0.0")
                    startInclusive.set(true)
                }
            }
        }
    }

    val commonMain = common("common:common") {
        bytecode(17)

        dependencies {
            compileOnly(mods.mixin)
        }
    }

    val common201 = common("common:20.1") {
        bytecode(17)
        dependsOn(commonMain)
    }
    val common211 = common("common:21.1") {
        bytecode(21)
        dependsOn(commonMain)
    }
    val common261 = common("common:26.1") {
        bytecode(25)
        dependsOn(commonMain)
    }

    val mixinsTranslator = "net.lenni0451.classtransform:mixinstranslator:1.15.1-SNAPSHOT"
    val fasterMixin = common("faster-mixin") {
        bytecode(17)
        dependsOn(commonMain)

        dependencies {
            compileOnly(mods.mixin)
            compileOnly("net.lenni0451.classtransform:core:1.15.1-SNAPSHOT") { isTransitive = false }
            compileOnly(mixinsTranslator) { isTransitive = false }
        }
    }

    val fasterModuleResolver = common("faster-module-resolver") {
        bytecode(17)
        dependsOn(commonMain)
    }

    val minecraft = common("minecraft") {
        bytecode(17)
        dependsOn(commonMain)
        // The common parent already supplies this same pack descriptor.
        sourceSet.resources.exclude("pack.mcmeta")
        mixins.from(file("src/minecraft/main/resources/lazyyyyy.entity_model_features.mixins.json"))
        sourceSet.resources.exclude("lazyyyyy.entity_model_features.mixins.json")
        mixins.from(file("src/minecraft/main/resources/lazyyyyy.minecraft.mixins.json"))
        sourceSet.resources.exclude("lazyyyyy.minecraft.mixins.json")
    }

    val minecraft201 = common("minecraft:20.1") {
        bytecode(17)
        dependsOn(minecraft)
        mixins.from(file("src/minecraft/20.1/main/resources/lazyyyyy.minecraft.20.1.mixins.json"))
        sourceSet.resources.exclude("lazyyyyy.minecraft.20.1.mixins.json")
    }
    val minecraft211 = common("minecraft:21.1") {
        bytecode(21)
        dependsOn(minecraft)
        mixins.from(file("src/minecraft/21.1/main/resources/lazyyyyy.minecraft.1.21.1.mixins.json"))
        sourceSet.resources.exclude("lazyyyyy.minecraft.1.21.1.mixins.json")
    }
    val rendererProviders = common("minecraft:renderer-providers") {
        bytecode(17)
        dependsOn(minecraft)
        mixins.from(file("src/minecraft/renderer-providers/main/resources/lazyyyyy.minecraft.renderer_providers.mixins.json"))
        sourceSet.resources.exclude("lazyyyyy.minecraft.renderer_providers.mixins.json")
    }
    val minecraft26 = common("minecraft:26") {
        bytecode(25)
        dependsOn(minecraft)
        mixins.from(file("src/minecraft/26/main/resources/lazyyyyy.minecraft.26.mixins.json"))
        sourceSet.resources.exclude("lazyyyyy.minecraft.26.mixins.json")
    }
    val minecraft261 = common("minecraft:26.1") {
        bytecode(25)
        dependsOn(minecraft26)
        mixins.from(file("src/minecraft/26.1/main/resources/lazyyyyy.minecraft.26.1.mixins.json"))
        sourceSet.resources.exclude("lazyyyyy.minecraft.26.1.mixins.json")
    }
    val minecraft262 = common("minecraft:26.2") {
        bytecode(25)
        dependsOn(minecraft26)
        mixins.from(file("src/minecraft/26.2/main/resources/lazyyyyy.minecraft.26.2.mixins.json"))
        sourceSet.resources.exclude("lazyyyyy.minecraft.26.2.mixins.json")
    }
    val minecraft264 = common("minecraft:26.4") {
        bytecode(25)
        dependsOn(minecraft26)
        mixins.from(file("src/minecraft/26.4/main/resources/lazyyyyy.minecraft.26.4.mixins.json"))
        sourceSet.resources.exclude("lazyyyyy.minecraft.26.4.mixins.json")
    }

    val minecraftApi = variantsOf("1.20.1" to minecraft201, "1.21" to minecraft211, "26.1" to minecraft26)
    val providerSources = variantsOf("1.20.1" to rendererProviders, "26.4" to minecraft264)
    val extractionSources = variantsOf("26.1" to minecraft261, "26.2" to minecraft262)
    val minecraftSources = minecraftApi + providerSources + extractionSources

    val fabricBootstrap = fabric("fabric:bootstrap") {
        configureRow(Game.MC201.mc)
        sourceSet.java.srcDirs(fasterMixin.sourceSet.java.srcDirs)
        sourceSet.resources.srcDirs(fasterMixin.sourceSet.resources.srcDirs)
        dependencies {
            compileOnly.add(mods.preloading(this@fabric))
            compileOnly.add(mixinsTranslator) { isTransitive = false }
            compileOnly.add(mods.mixin)
            compileOnly.add(mods.mixinExtrasCommon)
        }
    }

    val fabricCommon = common("fabric:common") {
        bytecode(17)
        dependsOn(commonMain, minecraft, fasterModuleResolver)
    }

    val commonApi = variantsOf("1.20.1" to common201, "1.21" to common211, "26.1" to common261)
    val fabricGames = games(MinecraftModLoader.fabric)
    val fabricTargets = fabricGames.associateWith { game ->
        fabric("fabric:${game.suffix}") {
            dependsOn(commonApi.forVersion(game.mc).single(), fabricCommon, *minecraftSources.forVersion(game.mc).toTypedArray())
            configureRow(game.mc)
        }
    }
    val fabricStandalone = fabricTargets.filterKeys { !it.mergeFabric26 }.values
    val fabricModern = fabricTargets.filterKeys { it.mergeFabric26 }.values

    val forgeBootstrap = forge("forge:bootstrap") {
        dependsOn(common201, fasterMixin, fasterModuleResolver)
        sourceSet.java.srcDir("src/forge/service/main/java")
        sourceSet.java.srcDir("src/forgelike/service/main/java")
        sourceSet.java.exclude("settingdust/lazyyyyy/forge/service/util/**")
        sourceSet.resources.srcDir("src/forge/service/main/resources")
        configureRow(Game.MC201.mc)
        klfMetadata()
        tasks.named(generateModsTomlTaskName) { enabled = false }
    }
    val forgeMinecraft = forge("forge:minecraft") {
        dependsOn(*minecraftSources.forVersion(Game.MC201.mc).toTypedArray())
        configureRow(Game.MC201.mc)
        dependencies { compileOnly.add("com.ldtteam:structurize:1.20.1-1.0.816@jar") }
        // Codev 0.1.10 loads EMF with a null MixinEnvironment during the build-time preview.
        mixinPreapplication.set(false)
        mixins.from(file("src/forge/minecraft/main/resources/$modId.forge.mixins.json"))
        sourceSet.resources.exclude("$modId.forge.mixins.json")
        mixins.from(file("src/forge/minecraft/main/resources/$modId.forge.modernfix.mixins.json"))
        sourceSet.resources.exclude("$modId.forge.modernfix.mixins.json")
        tasks.named<Jar>(jarTaskName) { manifest.attributes("ForgeVariant" to "LexForge") }
    }

    val neoforgeBootstrapCommon = common("neoforge:bootstrap:common") {
        bytecode(21)
        dependsOn(commonMain, fasterMixin, fasterModuleResolver)
    }

    val neoforgeBootstrap26 = common("neoforge:bootstrap:26") {
        bytecode(25)
        dependsOn(common261, neoforgeBootstrapCommon)
    }
    val neoforgeMinecraftCommon = common("neoforge:minecraft:common") {
        bytecode(21)
        dependsOn(minecraft)

        mixins.from(file("src/neoforge/minecraft/common/main/resources/$modId.neoforge.mixins.json"))
        // The Cloche Mixin registration also installs this resource in the output.
        sourceSet.resources.exclude("$modId.neoforge.mixins.json")
    }

    val neoforgeMinecraft26 = common("neoforge:minecraft:26") {
        bytecode(25)
        dependsOn(neoforgeMinecraftCommon)
    }
    val neoAdapters = variantsOf("1.21" to neoforgeMinecraftCommon, "26.1" to neoforgeMinecraft26)
    val neoSources = neoAdapters + minecraftSources
    val neoGames = games(MinecraftModLoader.neoforge)
    val neoSelected = neoGames.associate { it.mc to neoSources.forVersion(it.mc) }
    val neoBootstraps = neoGames.associateWith { game ->
        neoforge("neoforge:bootstrap:${game.suffix}") {
            if (game == Game.MC211) {
                dependsOn(common211, neoforgeBootstrapCommon)
                sourceSet.java.srcDirs("src/neoforge/service/main/java", "src/forgelike/service/main/java")
                sourceSet.java.exclude("settingdust/lazyyyyy/neoforge/service/util/**")
                sourceSet.resources.srcDir("src/neoforge/service/main/resources")
            } else {
                dependsOn(neoforgeBootstrap26)
            }
            configureRow(game.mc)
            klfMetadata()
            tasks.named(generateModsTomlTaskName) { enabled = false }
        }
    }
    val neoMods = neoGames.associateWith { game ->
        neoforge("neoforge:minecraft:${game.suffix}") {
            dependsOn(*neoSelected.getValue(game.mc).toTypedArray())
            configureRow(game.mc)
            tasks.named<Jar>(jarTaskName) { manifest.attributes("ForgeVariant" to "NeoForge") }
            // The merged NeoForge mod carries one named copy for 1.21.1 and 26.1.x.
            if (game == Game.MC211) {
                mixins.from(file("src/neoforge/minecraft/21.1/main/resources/$modId.neoforge.modernfix.mixins.json"))
                sourceSet.resources.exclude("$modId.neoforge.modernfix.mixins.json")
                mixins.from(file("src/neoforge/minecraft/21.1/main/resources/$modId.neoforge.1.21.1.render.mixins.json"))
                sourceSet.resources.exclude("$modId.neoforge.1.21.1.render.mixins.json")
            }
        }
    }

    // Classpaths: keep the boot ABI out of Cloche’s shared source-set graph.
    val fabricBootJar = tasks.register<Jar>("fabricBootJar") {
        archiveFileName.set("lazyyyyy-fabric-boot.jar")
        destinationDirectory.set(layout.buildDirectory.dir("libs/intermediates"))
        from(fabricBootstrap.sourceSet.output)
    }

    for (target in fabricTargets.values) with(target) {
        if (target in fabricModern) {
            // Internal Kotlin names must agree before the byte-for-byte merge check.
            tasks.named<KotlinJvmCompile>(sourceSet.getCompileTaskName("kotlin")) {
                compilerOptions.moduleName.set("${modId}_fabric26")
            }
        }
        metadata {
            entrypoint("main") { value.set("settingdust.lazyyyyy.fabric.LazyyyyyFabric::init") }
            entrypoint("client") { value.set("settingdust.lazyyyyy.fabric.LazyyyyyFabric::clientInit") }
        }
        // Only javac needs the boot ABI. A target dependency also feeds Cloche's
        // access-widening and common API stub tasks back into the boot JAR build.
        tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) {
            classpath += files(fabricBootJar.flatMap { it.archiveFile })
        }
        dependencies {
            compileOnly.add(mods.mixin)
            compileOnly.add(mods.mixinExtrasCommon)
            modCompileOnly(target, rootOwner, mods.fzzyConfig)
            modCompileOnly(target, rootOwner, mods.entityModelFeatures)
            modCompileOnly(target, rootOwner, mods.entityTextureFeatures)
            if (target.minecraftVersion.get() == Game.MC201.mc) modCompileOnly(target, rootOwner, mods.botania)
            implementation.add(mods.preloading(target))
            implementation.add(mods.betterLog4j.resolve(rootOwner))
            implementation.add(mods.coroutinesDebug.resolve(rootOwner))
            implementation.add(mods.coroutinesCore.resolve(rootOwner))
            implementation.add(mods.hash4j.resolve(rootOwner))
        }
    }
    forgeBootstrap.dependencies {
        compileOnly.add(mods.preloading(forgeBootstrap))
        compileOnly.add("net.lenni0451:Reflect:1.6.3")
        compileOnly.add("net.lenni0451.classtransform:core:1.15.1-SNAPSHOT")
        compileOnly.add("net.minecraftforge:eventbus:6.2.33") { isTransitive = false }
        compileOnly.add(mods.mixin)
        compileOnly.add(mods.mixinExtrasCommon)
    }
    forgeMinecraft.dependencies {
        implementation.add(mods.mixin)
        implementation.add(mods.mixinExtrasForge)
        runtimeOnly.add(mods.mixinSquaredForge)
    }
    for (target in listOf(fabricTargets.getValue(Game.MC201), forgeMinecraft,
        fabricTargets.getValue(Game.MC211), neoMods.getValue(Game.MC211))) {
        target.sourceSet.java.srcDir("src/minecraft/stellar-view/main/java")
        target.dependencies { modCompileOnly(target, rootOwner, mods.stellarView) }
    }
    for (target in listOf(forgeMinecraft, neoMods.getValue(Game.MC211))) {
        target.sourceSet.java.srcDir("src/forgelike/minecraft/main/java")
        target.dependencies { compileOnly.add(mods.mixinSquaredCommon) }
        rootOwner.dependencies.add(target.sourceSet.annotationProcessorConfigurationName, mods.mixinSquaredCommon)
    }
    for (target in neoBootstraps.values) {
        target.dependencies { implementation.add(mods.preloading(target)) }
    }
    val forgeLikeTargets = listOf(forgeMinecraft to forgeBootstrap) +
        neoMods.map { (game, mod) -> mod to neoBootstraps.getValue(game) }
    for ((target, bootstrap) in forgeLikeTargets) {
        target.klfMetadata()
        // The outer GAMELIBRARY owns the bootstrap packages in both dev and release.
        tasks.named<Jar>(target.jarTaskName) { exclude("settingdust/lazyyyyy/bootstrap/**") }
        target.dependencies {
            modCompileOnly(target, rootOwner, mods.fzzyConfig)
            modCompileOnly(target, rootOwner, mods.entityModelFeatures)
            modCompileOnly(target, rootOwner, mods.entityTextureFeatures)
            if (target == forgeMinecraft) {
                modCompileOnly(target, rootOwner, mods.botania)
                modCompileOnly(target, rootOwner, mods.geckolib)
                modCompileOnly(target, rootOwner, mods.warium)
            } else if (target == neoMods.getValue(Game.MC211)) {
                modCompileOnly(target, rootOwner, mods.kubejs)
                modCompileOnly(target, rootOwner, mods.wariumCE)
            }
            modImplementation(target, rootOwner, mods.klf)
            implementation.add(mods.coroutinesDebug.resolve(rootOwner))
            implementation.add(mods.coroutinesCore.resolve(rootOwner))
            implementation.add(mods.hash4j.resolve(rootOwner))
            compileOnly.add(mods.mixinExtrasCommon)
            compileOnly.add("net.lenni0451:Reflect:1.6.3")
            compileOnly.add(target(bootstrap))
        }
    }

    packaging(dev = true) {
        val bootstrapClasses = sharedClasses(commonMain.sourceSet, fasterModuleResolver.sourceSet)
        val fabricMerged = mergeFabricTargets("fabric-26") {
            members(*fabricModern.toTypedArray())
        }
        val fabricBundle = fabricContainer("fabric") {
            id = "${project.providers.gradleProperty("id").get()}_container"
            minimumLoader = "0.18"
            members(*fabricStandalone.reversed().toTypedArray())
            provide(bootstrapClasses, from = fabricStandalone.first())
            contents {
                from(rootOwner.file("icon.png")) { into("assets/$modId") }
                into("boot") {
                    from(fabricBootJar)
                }
            }
        }.apply {
            includePart(fabricMerged)
            developmentMinecraftVersions(*fabricGames.map { it.mc }.toTypedArray())
        }
        // Keep Forge-only libraries under the Forge mod, not in the universal JarJar index.
        val forgeMod = container("forgeMod", MinecraftModLoader.forge) {
            embedTarget(forgeMinecraft)
            // These libraries contain no mapped Minecraft references.
            fun includeLibrary(coordinate: String) {
                val (group, artifact, version) = coordinate.split(':')
                val library = rootOwner.configurations.detachedConfiguration(rootOwner.dependencies.create(coordinate))
                library.isTransitive = false
                val jar = rootOwner.tasks.register<ForgeVariantJar>("markForgeVariant-$artifact") {
                    inputJar.set(rootOwner.layout.file(library.elements.map { it.single().asFile }))
                    outputJar.set(rootOwner.layout.buildDirectory.file("forge-libraries/$artifact-$version.jar"))
                }.flatMap { it.outputJar }
                include(group, artifact, version, jar, jar)
            }
            includeLibrary(mods.mixinSquaredForge)
            includeLibrary(mods.mixinExtrasForge)
        }
        val forgeLikeBoot = rootOwner.tasks.register<Jar>("forgeLikeBootJar") {
            archiveFileName.set("lazyyyyy-mixin-boot.jar")
            destinationDirectory.set(rootOwner.layout.buildDirectory.dir("libs/intermediates"))
            from(forgeBootstrap.sourceSet.output) {
                include("settingdust/lazyyyyy/bootstrap/faster_mixin/**", "lazyyyyy.faster_mixin.classtransform.json")
            }
            manifest.attributes("Automatic-Module-Name" to "$modId.faster.mixin")
        }
        val forgeBundle = container("forge", MinecraftModLoader.forge) {
            val replacement = rootOwner.configurations.detachedConfiguration(
                rootOwner.dependencies.create("net.fabricmc:sponge-mixin:0.17.5+mixin.0.8.7")
            ).apply { isTransitive = false }
            includePart(forgeMod, project.group.toString(), "${project.name}-forge-minecraft", project.version.toString())
            embedTarget(forgeBootstrap) {
                exclude("settingdust/lazyyyyy/bootstrap/faster_mixin/**", "lazyyyyy.faster_mixin.classtransform.json")
            }
            contents {
                into("boot/forge-like") { from(forgeLikeBoot) }
                into("boot/forge") {
                    from(replacement) { rename { "sponge-mixin.jar" } }
                }
                manifest.attributes(
                    "FMLModType" to "GAMELIBRARY",
                    "Automatic-Module-Name" to "$modId.bootstrap",
                )
            }
        }
        val neoRanges = neoGames.compatibilityRanges()
        val neoLower = neoRanges.first().start
        val neoUpper = neoRanges.last().end
        val neoUnion = neoRanges.joinToString(",") {
            if (it.endExclusive) "[${it.start},${it.end})" else "[${it.start}]"
        }
        val neoMembers = neoMods.values
        val sharedByVersion = sharedSourcesByVersion(
            neoSelected.mapValues { (_, sources) -> (sources + listOf(commonMain, minecraft, neoforgeMinecraftCommon)).distinct() },
            neoMembers.map { it.minecraftVersion.get() },
        )
        val neoMod = mergeForgeTargets("neoforgeMerged") {
            members(*neoMembers.toTypedArray())
            metadataSource = neoMods.getValue(Game.MC211)
            compatibility = MinecraftRange(neoLower, neoUpper, endExclusive = true)
            minimumLoader = "1"
            metadata {
                withToml {
                    val text = asString()
                    val key = text.indexOf("logoFile =")
                    if (key >= 0) text.replace(key, key + "logoFile".length, "iconFile")
                    val bounds = "[$neoLower,$neoUpper)"
                    val offset = text.indexOf(bounds)
                    check(offset >= 0) { "Missing merged Minecraft dependency $bounds" }
                    text.replace(offset, offset + bounds.length, neoUnion)
                }
            }
            contents { from(rootOwner.file("icon.png")) { into("assets/$modId") } }
            files { member ->
                val shared = sharedByVersion.getValue(member.minecraftVersion.get())
                if (shared.isNotEmpty()) excludeClassesFrom(*shared.map { it.sourceSet }.toTypedArray())
            }
        }.apply {
            // Keep the adapter under the NeoForge parent, outside the universal JarJar index.
            // No game symbols: use the same unremapped library in both archives.
            val coordinate = mods.mixinSquaredNeoForge
            val (group, artifact, version) = coordinate.split(':')
            val library = rootOwner.configurations.detachedConfiguration(rootOwner.dependencies.create(coordinate))
            library.isTransitive = false
            val jar = rootOwner.layout.file(library.elements.map { it.single().asFile })
            include(group, artifact, version, jar, jar)
        }
        rootOwner.tasks.matching { it.name == "neoforgeMergedGenerateModsToml" }.configureEach {
            inputs.property("minecraftVersionUnion", neoUnion)
        }
        val neoBundle = container("neoforge", MinecraftModLoader.neoforge) {
            developmentMinecraftVersions(*neoGames.map { it.mc }.toTypedArray())
            includePart(neoMod, project.group.toString(), "${project.name}-neoforge-merged", project.version.toString())
            embedTarget(neoBootstraps.getValue(Game.MC211)) {
                exclude("settingdust/lazyyyyy/bootstrap/faster_mixin/**", "lazyyyyy.faster_mixin.classtransform.json")
            }
            embedTarget(neoBootstraps.getValue(Game.MC261)) {
                exclude("lazyyyyy.faster_mixin.classtransform.json")
                excludeClassesFrom(commonMain.sourceSet, fasterMixin.sourceSet, fasterModuleResolver.sourceSet, neoforgeBootstrapCommon.sourceSet)
            }
            // The release filename would otherwise give the outer library the inner mod ID.
            contents { into("boot/forge-like") { from(forgeLikeBoot) } }
            contents { manifest.attributes("FMLModType" to "GAMELIBRARY", "Automatic-Module-Name" to "$modId.bootstrap") }
        }
        finalJar {
            parts(fabricBundle, forgeBundle, neoBundle)
            provide(bootstrapClasses, from = forgeBundle)
            files { part ->
                if (part === neoBundle) {
                    excludeClassesFrom(commonMain.sourceSet, fasterMixin.sourceSet, fasterModuleResolver.sourceSet)
                    exclude("settingdust/lazyyyyy/bootstrap/service/**")
                }
            }
        }
    }

    for (row in rows.values) {
        val (loader, game) = row
        val mc = game.mc
        val name = "version:${loader.name}:${game.suffix}"
        val runTarget = when (loader) {
            MinecraftModLoader.fabric -> fabric(name) {}
            MinecraftModLoader.forge -> forge(name) {}
            MinecraftModLoader.neoforge -> neoforge(name) {}
            else -> error("Unsupported runtime: $loader $mc")
        }
        runTarget.configureRow(mc)
        rootOwner.configureClient(runTarget, row, mods, kotlin.coreLibrariesVersion)
    }

    // Runtime-only rows load the packaged mod; they must not supply root common API stubs.
    val rootCommon = commonTargets.getByName("common")
    targets.filter { it.name.startsWith("version:") }.forEach { it.dependsOn.remove(rootCommon) }

    standardPublishing { merged("maven") }
}

// Compile against the shared classes from one target without starting Minecraft.
val regression = sourceSets.create("regressionTest") {
    java.srcDirs("tests/lazy-resource-map", "tests/minecraft-version")
    kotlin.srcDirs("tests/renderer-async", "tests/renderer-events", "src/minecraft/test/kotlin")
    kotlin.exclude("ModernFixLayerTest.kt") // Requires external mod jars and a named client classpath.
}
// Compile just the standalone state machine, without adding another Minecraft target to the classpath.
tasks.named<JavaCompile>(regression.compileJavaTaskName) {
    source(sourceSets.named("neoforgeMinecraft211").map { it.java.matching {
        include("settingdust/lazyyyyy/neoforge/render/HighlightFrames.java")
    } })
}
dependencies {
    add(regression.implementationConfigurationName, files(sourceSets.named("fabric201").map { it.output.classesDirs }))
    add(regression.implementationConfigurationName, kotlin("stdlib"))
    add(regression.implementationConfigurationName, "junit:junit:4.13.2")
    add(regression.implementationConfigurationName, "org.joml:joml:1.10.5")
}
val regressionTest = tasks.register<Test>("regressionTest") {
    group = "verification"
    testClassesDirs = regression.output.classesDirs
    classpath = regression.runtimeClasspath
    useJUnit()
    enableAssertions = true
    timeout.set(Duration.ofMinutes(2))
}
tasks.check { dependsOn(regressionTest) }

// The Linux workflows provide Python 3.11+. Local JVM builds need no Python installation.
val checkPython = providers.gradleProperty("checkPython").orElse(
    providers.environmentVariable("GITHUB_ACTIONS").filter { it == "true" }.map { "python3" }
)
if (checkPython.isPresent) {
    val archive = tasks.named<Jar>("finalJar").flatMap { it.archiveFile }
    for (script in listOf("verify_bootstrap", "minecraft-version/verify_renderers", "faster-mixin/verify_reader")) {
        val verify = tasks.register<Exec>(script.substringAfter('/')) {
            group = "verification"
            commandLine(checkPython.get(), "-B", "tests/$script.py")
            if (script != "verify_bootstrap") {
                inputs.file(archive)
                args(archive.get().asFile)
            }
        }
        tasks.check { dependsOn(verify) }
    }
}
