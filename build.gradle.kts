@file:Suppress("UnstableApiUsage")

import cloche.standard.*
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.attributes.IncludeTransformationStateAttribute
import earth.terrarium.cloche.api.metadata.CommonMetadata
import earth.terrarium.cloche.api.target.*
import earth.terrarium.cloche.api.target.compilation.Compilation
import earth.terrarium.cloche.util.target
import net.msrandom.minecraftcodev.runs.task.WriteClasspathFile
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile
import java.lang.module.ModuleDescriptor.Version as ReleaseVersion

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
}

val modId = providers.gradleProperty("id").get()
val rootOwner = project
group = "settingdust.lazyyyyy"
base { archivesName.set(providers.gradleProperty("archive_name")) }

repositories {
    maven("https://ldtteam.jfrog.io/artifactory/modding/") {
        content { includeModule("com.ldtteam", "structurize") }
    }
    maven("https://maven.fzzyhmstrs.me/") { content { includeGroup("me.fzzyhmstrs") } }
    maven("https://maven.bawnorton.com/releases/") { content { includeGroup("com.github.bawnorton.mixinsquared") } }
    maven("https://maven.lenni0451.net/snapshots/") { content { includeGroupAndSubgroups("net.lenni0451") } }
}

enum class Game(
    val mc: String, val lower: String, val upper: String,
    val featureVersion: String,
) {
    MC201("1.20.1", "1.20.1", "1.20.1", "1.20.1"),
    MC211("1.21.1", "1.21", "1.22", "1.21"),
    MC261("26.1.2", "26.1", "26.2", "26.1"),
    MC262("26.2", "26.2", "26.3", "26.1"),
    MC263("26.3", "26.3", "26.4", "26.1"),
    MC264("26.4", "26.4", "26.5", "26.1"),
}

data class Row(
    val loader: MinecraftModLoader, val game: Game, val platformVersion: String,
    val preloadingPlatform: String, val fzzySuffix: String,
    val fabricApi: String? = null, val klfSuffix: String? = null,
    val preloadingAbi: String? = null, val klfVersion: String = "2.20.1",
) {
    val mc get() = game.mc
}

val rows = listOf(
    Row(MinecraftModLoader.fabric, Game.MC201, "0.20.1", "fabric", "+1.20.1", "0.92.13+1.20.1"),
    Row(MinecraftModLoader.fabric, Game.MC211, "0.20.1", "fabric", "+1.21", "0.116.19+1.21.1"),
    Row(MinecraftModLoader.fabric, Game.MC261, "0.20.1", "fabric", "+26.1", "0.155.4+26.1.2"),
    Row(MinecraftModLoader.fabric, Game.MC262, "0.20.1", "fabric", "+26.1", "0.161.2+26.2"),
    Row(MinecraftModLoader.fabric, Game.MC263, "0.20.1", "fabric", "+26.1", "0.169.4+26.3"),
    Row(MinecraftModLoader.fabric, Game.MC264, "0.20.1", "fabric", "+26.1", "0.169.4+26.4"),
    Row(MinecraftModLoader.forge, Game.MC201, "1.20.1-47.4.29", "forge-modlauncher", "+1.20.1+forge", klfSuffix = "2.0+forge"),
    Row(MinecraftModLoader.neoforge, Game.MC211, "21.1.268", "neoforge-modlauncher", "+1.21+neoforge", klfSuffix = "3.0+neoforge"),
    Row(MinecraftModLoader.neoforge, Game.MC261, "26.1.2.130", "neoforge-fancy-mod-loader", "+26.1+neoforge", klfSuffix = "3.1+neoforge"),
    Row(MinecraftModLoader.neoforge, Game.MC262, "26.2.0.95", "neoforge-fancy-mod-loader", "+26.1+neoforge", klfSuffix = "3.1+neoforge", preloadingAbi = "26.1.2"),
    Row(MinecraftModLoader.neoforge, Game.MC263, "26.3.0.119", "neoforge-early-bootstrap", "+26.1+neoforge", klfSuffix = "3.1+neoforge", preloadingAbi = "26.3"),
    Row(MinecraftModLoader.neoforge, Game.MC264, "26.4.0.33-beta", "neoforge-early-bootstrap", "+26.1+neoforge", klfSuffix = "3.1+neoforge", preloadingAbi = "26.3", klfVersion = "2.20.2"),
).let { targets ->
    targets.associateBy { it.loader to it.mc }.also { require(it.size == targets.size) { "Duplicate loader and Minecraft version" } }
}
fun games(loader: MinecraftModLoader) = rows.values.filter { it.loader == loader }
    .map { it.game }.sortedBy { ReleaseVersion.parse(it.lower) }
    .also { games ->
        games.zipWithNext().forEach { (a, b) ->
            val order = ReleaseVersion.parse(a.upper).compareTo(ReleaseVersion.parse(b.lower))
            require(order < 0 || order == 0 && a.lower != a.upper) { "Overlapping $loader targets: $a and $b" }
        }
    }
val fabricGames = games(MinecraftModLoader.fabric)
val neoGames = games(MinecraftModLoader.neoforge)

val platforms = mapOf(
    MinecraftModLoader.fabric to ("net.fabricmc" to "fabric-loader"),
    MinecraftModLoader.forge to ("net.minecraftforge" to "forge"),
    MinecraftModLoader.neoforge to ("net.neoforged" to "neoforge"),
)
val loaderPlatform = multiversionDependencies.create("platform") {
    resolve(group = { loader, _ -> platforms[loader]?.first }, artifact = { loader, _ -> platforms[loader]?.second },
        version = { loader, mc -> rows[loader to mc]?.platformVersion })
}
val fabricApiSpec = multiversionDependencies.create("fabricApi") {
    group = "net.fabricmc.fabric-api"; artifact = "fabric-api"
    resolve(version = { loader, mc -> rows[loader to mc]?.fabricApi })
}
val klf = multiversionDependencies.create("klf") {
    group = "dev.nyon"; artifact = "KotlinLangForge"
    resolve(version = { loader, mc ->
        rows[loader to mc]?.run { klfSuffix?.let { "$klfVersion-k2.5.0-$it" } }
    })
}
val fzzyConfig = multiversionDependencies.create("fzzyConfig") {
    group = "me.fzzyhmstrs"; artifact = "fzzy_config"
    resolve(version = { loader, mc -> rows[loader to mc]?.fzzySuffix?.let { "0.7.7$it" } })
}
val botania = multiversionDependencies.create("botania") {
    group = "maven.modrinth"; artifact = "botania"
    resolve(version = { loader, mc -> if (mc == "1.20.1") "1.20.1-456-${loader.name}" else null })
}
val entityModelFeatures = multiversionDependencies.create("entityModelFeatures") {
    group = "maven.modrinth"; artifact = "entity-model-features"
    resolve(version = { loader, mc ->
        val version = rows[loader to mc]?.game?.featureVersion
        version?.let { "3.3.16-${loader.name}-$it" }
    })
}
val entityTextureFeatures = multiversionDependencies.create("entityTextureFeatures") {
    group = "maven.modrinth"; artifact = "entitytexturefeatures"
    resolve(version = { loader, mc ->
        val version = rows[loader to mc]?.game?.featureVersion
        version?.let { "7.2.9-${loader.name}-$it" }
    })
}
val preloadingTricks = multiversionDependencies.create("preloadingTricks") {
    group = "settingdust.preloading_tricks"; artifact = "PreloadingTricks"
    resolve(version = { loader, mc -> rows[loader to mc]?.let { "3.8.1" } })
}

fun MinecraftTarget.preloading() = preloadingTricks.resolve(this, project).apply {
    val row = rows.getValue(multiversionLoader() to minecraftVersion.get())
    val variant = row.preloadingPlatform
    val capability = "$group:$name-platform-$variant"
    capabilities { requireCapability(capability) }
    // Match the Cloche ABI published by Preloading Tricks.
    attributes { attribute(Attribute.of("earth.terrarium.cloche.version", String::class.java), "0.2.7+terrarium.0.19.13") }
    // The single Fabric publication targets the 1.20.1 ABI across all Fabric rows.
    if (variant == "fabric") {
        // The producer's runtime POM also brings the entire 1.20.1 Fabric API into every row.
        // Each target supplies its own API on the mod (remapped) classpath instead.
        exclude(group = "net.fabricmc.fabric-api")
        // Minecraft supplies Guava; additionalclassprovider must not upgrade the game library.
        exclude(group = "com.google.guava", module = "guava")
        attributes {
            attribute(Attribute.of("io.github.mcgradleconventions.version", String::class.java), "1.20.1")
            attribute(Attribute.of("earth.terrarium.cloche.minecraftVersion", String::class.java), "1.20.1")
            // This loader bootstrap contains no game symbols; consume the published raw ABI.
            attribute(IncludeTransformationStateAttribute.ATTRIBUTE, IncludeTransformationStateAttribute.None)
            attribute(Attribute.of("earth.terrarium.cloche.remapped", Boolean::class.javaObjectType), false)
            attribute(Attribute.of("earth.terrarium.cloche.remap-scope", String::class.java), "raw")
        }
    }
    row.preloadingAbi?.let { abi ->
        // Compile against the published bootstrap ABI without importing its Minecraft platform.
        exclude(group = "net.neoforged", module = "neoforge")
        attributes {
            attribute(Attribute.of("io.github.mcgradleconventions.version", String::class.java), abi)
            attribute(Attribute.of("earth.terrarium.cloche.minecraftVersion", String::class.java), abi)
        }
    }
    exclude(group = "org.ow2.asm")
}

val mixin = "org.spongepowered:mixin:0.8.7"
val mixinExtrasVersion = "0.5.5"
val mixinExtrasCommon = "io.github.llamalad7:mixinextras-common:$mixinExtrasVersion"
val mixinExtrasForge = "io.github.llamalad7:mixinextras-forge:$mixinExtrasVersion"
val mixinSquaredVersion = "0.3.9"
val mixinSquaredCommon = "com.github.bawnorton.mixinsquared:mixinsquared-common:$mixinSquaredVersion"
val mixinSquaredForge = "com.github.bawnorton.mixinsquared:mixinsquared-forge:$mixinSquaredVersion"
val hash4j = multiversionDependencies.create("hash4j") {
    group = "com.dynatrace.hash4j"; version = "0.31.0"
}
val coroutinesDebug = multiversionDependencies.create("coroutinesDebug") {
    group = "org.jetbrains.kotlinx"; artifact = "kotlinx-coroutines-debug"; version = "1.11.0"
}
val coroutinesCore = multiversionDependencies.create("coroutinesCore") {
    group = "org.jetbrains.kotlinx"; artifact = "kotlinx-coroutines-core-jvm"; version = "1.11.0"
}
val betterLog4j = multiversionDependencies.create("betterLog4jConfig") {
    group = "maven.modrinth"; artifact = "better-log4j-config"; version = "XdsEPYxN"
}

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
        val resolved = loaderPlatform.resolve(this, rootOwner).version!!
        loaderVersion.set(if (this is ForgeTarget) resolved.removePrefix("$mc-") else resolved)
        if (mc.startsWith("1.")) mappings {
            official()
            parchment(if (mc == "1.20.1") "2023.09.03" else "2024.11.17")
        }
        bytecode(when (mc) { "1.20.1" -> 17; "1.21.1" -> 21; else -> 25 })
        val game = rows.getValue(multiversionLoader() to mc).game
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
            fabricApi(project, fabricApiSpec.resolve(this, project).version!!)
            languageSupport(project, kotlinRuntime = "net.fabricmc:fabric-language-kotlin:1.14.4+kotlin.2.5.0")
        }
    }

    fun ForgeLikeTarget.klfMetadata() {
        metadata {
            modLoader.set("klf")
            loaderVersion("1")
            dependency { modId.set("preloading_tricks"); type.set(CommonMetadata.Dependency.Type.Required) }
        }
    }

    val commonMain = common("common:common") {
        bytecode(17)

        dependencies {
            compileOnly("org.spongepowered:mixin:0.8.7")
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

    val fasterMixin = common("faster-mixin") {
        bytecode(17)
        dependsOn(commonMain)

        dependencies {
            compileOnly("org.spongepowered:mixin:0.8.7")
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
        configureRow("1.20.1")
        sourceSet.java.srcDirs(fasterMixin.sourceSet.java.srcDirs)
        sourceSet.resources.srcDirs(fasterMixin.sourceSet.resources.srcDirs)
        dependencies {
            compileOnly.add(preloading())
            compileOnly.add(mixin)
            compileOnly.add(mixinExtrasCommon)
        }
    }

    val fabricCommon = common("fabric:common") {
        bytecode(17)
        dependsOn(commonMain, minecraft, fasterModuleResolver)
    }

    val fabric201 = fabric("fabric:20.1") {
        dependsOn(common201, fabricCommon, *minecraftSources.forVersion(Game.MC201.mc).toTypedArray())
        configureRow("1.20.1")
    }

    val fabric211 = fabric("fabric:21.1") {
        dependsOn(common211, fabricCommon, *minecraftSources.forVersion(Game.MC211.mc).toTypedArray())
        configureRow("1.21.1")
    }

    val fabric261 = fabric("fabric:26.1") {
        dependsOn(common261, fabricCommon, *minecraftSources.forVersion(Game.MC261.mc).toTypedArray())
        configureRow("26.1.2")
    }

    val forgeBootstrap = forge("forge:bootstrap") {
        dependsOn(common201, fasterMixin, fasterModuleResolver)
        sourceSet.java.srcDir("src/forge/service/main/java")
        sourceSet.java.srcDir("src/forgelike/service/main/java")
        sourceSet.java.exclude("settingdust/lazyyyyy/forge/service/util/**")
        sourceSet.resources.srcDir("src/forge/service/main/resources")
        configureRow("1.20.1")
        klfMetadata()
        tasks.named(generateModsTomlTaskName) { enabled = false }
    }
    val forgeMinecraft = forge("forge:minecraft") {
        dependsOn(*minecraftSources.forVersion(Game.MC201.mc).toTypedArray())
        configureRow("1.20.1")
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

    val neoforgeBootstrap211 = neoforge("neoforge:bootstrap:21.1") {
        dependsOn(common211, neoforgeBootstrapCommon)
        sourceSet.java.srcDirs("src/neoforge/service/main/java", "src/forgelike/service/main/java")
        sourceSet.java.exclude("settingdust/lazyyyyy/neoforge/service/util/**")
        sourceSet.resources.srcDir("src/neoforge/service/main/resources")
        configureRow("1.21.1")
        klfMetadata()
        tasks.named(generateModsTomlTaskName) { enabled = false }
    }

    val neoforgeBootstrap26 = common("neoforge:bootstrap:26") {
        bytecode(25)
        dependsOn(common261, neoforgeBootstrapCommon)
    }
    val neoforgeBootstrap261 = neoforge("neoforge:bootstrap:26.1") {
        dependsOn(neoforgeBootstrap26)
        configureRow("26.1.2")
        klfMetadata()
        tasks.named(generateModsTomlTaskName) { enabled = false }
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
    val neoSelected = neoGames.associate { it.mc to neoSources.forVersion(it.mc) }

    val neoforgeMinecraft211 = neoforge("neoforge:minecraft:21.1") {
        dependsOn(*neoSelected.getValue(Game.MC211.mc).toTypedArray())
        configureRow("1.21.1")
        tasks.named<Jar>(jarTaskName) { manifest.attributes("ForgeVariant" to "NeoForge") }
    }

    val neoforgeMinecraft261 = neoforge("neoforge:minecraft:26.1") {
        dependsOn(*neoSelected.getValue(Game.MC261.mc).toTypedArray())
        configureRow("26.1.2")
        tasks.named<Jar>(jarTaskName) { manifest.attributes("ForgeVariant" to "NeoForge") }
    }

    val fabric26 = fabricGames.filter { it.mc.startsWith("26.") && it != Game.MC261 }.map { game ->
        val mc = game.mc
        fabric("fabric:$mc") {
            dependsOn(common261, fabricCommon, *minecraftSources.forVersion(mc).toTypedArray())
            configureRow(mc)
        }
    }
    val neo26 = neoGames.filter { it.mc.startsWith("26.") && it != Game.MC261 }.map { game ->
        val mc = game.mc
        val bootstrap = neoforge("neoforge:bootstrap:$mc") {
            dependsOn(neoforgeBootstrap26)
            configureRow(mc)
            klfMetadata()
            tasks.named(generateModsTomlTaskName) { enabled = false }
        }
        val mod = neoforge("neoforge:minecraft:$mc") {
            dependsOn(*neoSelected.getValue(mc).toTypedArray())
            configureRow(mc)
            tasks.named<Jar>(jarTaskName) { manifest.attributes("ForgeVariant" to "NeoForge") }
        }
        mod to bootstrap
    }
    val fabricBootJar = tasks.register<Jar>("fabricBootJar") {
        archiveFileName.set("lazyyyyy-fabric-boot.jar")
        destinationDirectory.set(layout.buildDirectory.dir("libs/intermediates"))
        from(fabricBootstrap.sourceSet.output)
    }

    for (target in listOf(fabric201, fabric211, fabric261) + fabric26) with(target) {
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
            compileOnly.add(mixin)
            compileOnly.add(mixinExtrasCommon)
            modCompileOnly(target, rootOwner, fzzyConfig)
            modCompileOnly(target, rootOwner, entityModelFeatures)
            modCompileOnly(target, rootOwner, entityTextureFeatures)
            if (target == fabric201) modCompileOnly(target, rootOwner, botania)
            implementation.add(target.preloading())
            implementation.add(betterLog4j.resolve(rootOwner))
            implementation.add(coroutinesDebug.resolve(rootOwner))
            implementation.add(coroutinesCore.resolve(rootOwner))
            implementation.add(hash4j.resolve(rootOwner))
        }
    }
    forgeBootstrap.dependencies {
        compileOnly.add(forgeBootstrap.preloading())
        compileOnly.add("net.lenni0451:Reflect:1.6.3")
        compileOnly.add("net.lenni0451.classtransform:core:1.15.1-SNAPSHOT")
        compileOnly.add("net.minecraftforge:eventbus:6.2.33") { isTransitive = false }
        compileOnly.add(mixin)
        compileOnly.add(mixinExtrasCommon)
    }
    forgeMinecraft.dependencies {
        implementation.add(mixin)
        implementation.add(mixinExtrasForge)
        compileOnly.add(mixinSquaredCommon)
        runtimeOnly.add(mixinSquaredForge)
    }
    rootOwner.dependencies.add(forgeMinecraft.sourceSet.annotationProcessorConfigurationName, mixinSquaredCommon)
    for (target in listOf(neoforgeBootstrap211, neoforgeBootstrap261) + neo26.map { it.second }) {
        target.dependencies { implementation.add(target.preloading()) }
    }
    for ((target, bootstrap) in listOf(
        forgeMinecraft to forgeBootstrap, neoforgeMinecraft211 to neoforgeBootstrap211, neoforgeMinecraft261 to neoforgeBootstrap261,
    ) + neo26) {
        target.klfMetadata()
        // The outer GAMELIBRARY owns the bootstrap packages in both dev and release.
        tasks.named<Jar>(target.jarTaskName) { exclude("settingdust/lazyyyyy/bootstrap/**") }
        target.dependencies {
            modCompileOnly(target, rootOwner, fzzyConfig)
            modCompileOnly(target, rootOwner, entityModelFeatures)
            modCompileOnly(target, rootOwner, entityTextureFeatures)
            if (target == forgeMinecraft) modCompileOnly(target, rootOwner, botania)
            modImplementation(target, rootOwner, klf)
            implementation.add(coroutinesDebug.resolve(rootOwner))
            implementation.add(coroutinesCore.resolve(rootOwner))
            implementation.add(hash4j.resolve(rootOwner))
            compileOnly.add(mixinExtrasCommon)
            compileOnly.add("net.lenni0451:Reflect:1.6.3")
            compileOnly.add(target(bootstrap))
        }
    }

    packaging(dev = true) {
        val fabricBundle = fabricContainer("fabric") {
            id = "${project.providers.gradleProperty("id").get()}_container"
            minimumLoader = "0.18"
            members(fabric261, fabric211, fabric201, *fabric26.toTypedArray())
            contents {
                into("boot") {
                    from(fabricBootJar)
                }
            }
        }.apply { developmentMinecraftVersions(*fabricGames.map { it.mc }.toTypedArray()) }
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
            includeLibrary(mixinSquaredForge)
            includeLibrary(mixinExtrasForge)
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
                into("boot/forge") {
                    from(forgeLikeBoot)
                    from(replacement) { rename { "sponge-mixin.jar" } }
                }
                manifest.attributes(
                    "FMLModType" to "GAMELIBRARY",
                    "Automatic-Module-Name" to "$modId.bootstrap",
                )
            }
        }
        // Cloche accepts one interval. Preserve gaps in the published Maven version union.
        val neoRanges = mutableListOf<MinecraftRange>()
        for (game in neoGames) {
            val previous = neoRanges.lastOrNull()
            val start = if (previous?.end == game.lower) neoRanges.removeLast().start else game.lower
            neoRanges += MinecraftRange(start, game.upper, endExclusive = true)
        }
        val neoLower = neoRanges.first().start
        val neoUpper = neoRanges.last().end
        val neoUnion = neoRanges.joinToString(",") { "[${it.start},${it.end})" }
        val neoMembers = listOf(neoforgeMinecraft211, neoforgeMinecraft261) + neo26.map { it.first }
        val sharedByVersion = sharedSourcesByVersion(
            neoSelected.mapValues { (_, sources) -> (sources + listOf(commonMain, minecraft, neoforgeMinecraftCommon)).distinct() },
            neoMembers.map { it.minecraftVersion.get() },
        )
        val neoMod = mergeForgeTargets("neoforgeMerged") {
            members(*neoMembers.toTypedArray())
            metadataSource = neoforgeMinecraft211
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
        }
        rootOwner.tasks.matching { it.name == "neoforgeMergedGenerateModsToml" }.configureEach {
            inputs.property("minecraftVersionUnion", neoUnion)
        }
        val neoBundle = container("neoforge", MinecraftModLoader.neoforge) {
            developmentMinecraftVersions(*neoGames.map { it.mc }.toTypedArray())
            includePart(neoMod, project.group.toString(), "${project.name}-neoforge-merged", project.version.toString())
            embedTarget(neoforgeBootstrap211) {
                exclude("settingdust/lazyyyyy/bootstrap/faster_mixin/**", "lazyyyyy.faster_mixin.classtransform.json")
            }
            embedTarget(neoforgeBootstrap261) {
                exclude("lazyyyyy.faster_mixin.classtransform.json")
                excludeClassesFrom(commonMain.sourceSet, fasterMixin.sourceSet, fasterModuleResolver.sourceSet, neoforgeBootstrapCommon.sourceSet)
            }
            // The release filename would otherwise give the outer library the inner mod ID.
            contents { into("boot/neoforge") { from(forgeLikeBoot) } }
            contents { manifest.attributes("FMLModType" to "GAMELIBRARY", "Automatic-Module-Name" to "$modId.bootstrap") }
        }
        finalJar {
            parts(fabricBundle, forgeBundle, neoBundle)
            files { part ->
                if (part === neoBundle) {
                    excludeClassesFrom(commonMain.sourceSet, fasterMixin.sourceSet, fasterModuleResolver.sourceSet)
                    exclude("settingdust/lazyyyyy/bootstrap/service/**")
                }
            }
        }
    }

    for (row in rows.values) {
        val key = row.loader to row.mc
        val (loader, mc) = key
        val suffix = if (mc.startsWith("1.")) mc.removePrefix("1.") else row.game.lower
        val name = "version:${loader.name}:$suffix"
        val runTarget = when (loader) {
            MinecraftModLoader.fabric -> fabric(name) {}
            MinecraftModLoader.forge -> forge(name) {}
            MinecraftModLoader.neoforge -> neoforge(name) {}
            else -> error("Unsupported runtime: $key")
        }
        runTarget.configureRow(mc)
        runTarget.runs { client {
            jvmArguments("-Dmixin.debug.verbose=true", "-Dmixin.debug.export=true", "-Dclasstransform.dumpClasses=true")
            if (runTarget is ForgeLikeTarget) env("MOD_CLASSES", "")
        } }
        runTarget.developmentTarget(project) { runtimePart(loader.name) }
        if (runTarget is FabricTarget) {
            runTarget.dependencies { modRuntimeOnly.add(runTarget.preloading()) }
        }
        if (runTarget is ForgeLikeTarget) {
            val preload = runTarget.preloading().apply { isTransitive = false }
            if (loader == MinecraftModLoader.neoforge && mc.startsWith("26.")) {
                runTarget.dependencies { runtimeOnly.add(preload) }
            } else runTarget.legacyClasspath.add(preload)
            val languageProvider = klf.resolve(runTarget, project)
            if (loader == MinecraftModLoader.forge) {
                // Discover KLF alongside JavaFML, not in the earlier bootstrap layer.
                runTarget.dependencies { runtimeOnly.add(languageProvider) { isTransitive = false } }
                val runtime = configurations.named(runTarget.sourceSet.runtimeClasspathConfigurationName)
                tasks.withType<WriteClasspathFile>().matching { it.name == "writeVersionForge201LegacyClasspath" }.configureEach {
                    // Both paths must use the same transformed fmlloader. Forge also matches
                    // the first forge-* JAR as Minecraft, so client-extra must follow it.
                    val original = rootOwner.files(classpath.from.toList())
                    classpath.setFrom(
                        original.filter { !it.name.startsWith("fmlloader-") && !it.name.endsWith("-client-extra.jar") },
                        rootOwner.files(runtime).filter { it.name.startsWith("fmlloader-") },
                        original.filter { it.name.endsWith("-client-extra.jar") },
                    )
                }
            } else if (mc.startsWith("26.")) {
                // The development launcher loads stdlib before KLF’s nested libraries.
                val reflect = "org.jetbrains.kotlin:kotlin-reflect:${kotlin.coreLibrariesVersion}"
                runTarget.dependencies {
                    runtimeOnly.add(languageProvider) { isTransitive = false }
                    runtimeOnly.add(reflect) { isTransitive = false }
                }
            } else runTarget.legacyClasspath.add(languageProvider)
        }
    }

    // Runtime-only rows load the packaged mod; they must not supply root common API stubs.
    val rootCommon = commonTargets.getByName("common")
    targets.filter { it.name.startsWith("version:") }.forEach { it.dependsOn.remove(rootCommon) }

    standardPublishing { merged("maven") }
}
