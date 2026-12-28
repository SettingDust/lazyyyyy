package lazyyyyy

import cloche.standard.*
import earth.terrarium.cloche.api.attributes.IncludeTransformationStateAttribute
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.target.MinecraftTarget
import org.gradle.api.Project
import org.gradle.api.attributes.Attribute
import org.gradle.kotlin.dsl.*

class ModDependencies(private val project: Project, multiversionDependencies: MultiversionDependencies) {
    private val platforms = mapOf(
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
    val geckolib = multiversionDependencies.create("geckolib") {
        group = "maven.modrinth"; artifact = "geckolib"; version = "l8N3pwg6" // Forge 1.20.1, 4.8.6
    }
    val warium = multiversionDependencies.create("warium") {
        group = "maven.modrinth"; artifact = "warium"; version = "IEr2tkzA" // Forge 1.20.1, 1.3.12
    }
    val wariumCE = multiversionDependencies.create("wariumCE") {
        group = "curse.maven"; artifact = "warium-ce-1708102"; version = "9125356" // NeoForge 1.21.1, 1.0.4
    }
    val kubejs = multiversionDependencies.create("kubejs") {
        group = "maven.modrinth"; artifact = "kubejs"; version = "GDXCpKlp" // NeoForge 1.21.1, 2101.7.2-build.381
    }
    val stellarView = multiversionDependencies.create("stellarView") {
        group = "maven.modrinth"; artifact = "stellarview"
        // Stellar View 0.5.3 publishes a separate artifact per loader and game version.
        resolve(version = { loader, mc ->
            when (loader to mc) {
                MinecraftModLoader.fabric to Game.MC201.mc -> "Eoc7OhvS"
                MinecraftModLoader.forge to Game.MC201.mc -> "TeocbE6L"
                MinecraftModLoader.fabric to Game.MC211.mc -> "KXBFkVRh"
                MinecraftModLoader.neoforge to Game.MC211.mc -> "g6rSPP7e"
                else -> null
            }
        })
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
    private val preloadingTricks = multiversionDependencies.create("preloadingTricks") {
        group = "settingdust.preloading_tricks"; artifact = "PreloadingTricks"
        resolve(version = { loader, mc -> rows[loader to mc]?.let { "4.0.0" } })
    }

    val mixin = "org.spongepowered:mixin:0.8.7"
    val mixinExtrasVersion = "0.5.5"
    val mixinExtrasCommon = "io.github.llamalad7:mixinextras-common:$mixinExtrasVersion"
    val mixinExtrasForge = "io.github.llamalad7:mixinextras-forge:$mixinExtrasVersion"
    val mixinSquaredVersion = "0.3.9"
    val mixinSquaredCommon = "com.github.bawnorton.mixinsquared:mixinsquared-common:$mixinSquaredVersion"
    val mixinSquaredForge = "com.github.bawnorton.mixinsquared:mixinsquared-forge:$mixinSquaredVersion"
    val mixinSquaredNeoForge = "com.github.bawnorton.mixinsquared:mixinsquared-neoforge:$mixinSquaredVersion"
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

    fun preloading(target: MinecraftTarget) = preloadingTricks.resolve(target, project).apply {
        val row = rows.getValue(target.multiversionLoader() to target.minecraftVersion.get())
        val variant = row.preloadingPlatform
        val capability = "$group:$name-platform-$variant"
        capabilities { requireCapability(capability) }
        // Match the Cloche ABI published by Preloading Tricks.
        attributes { attribute(Attribute.of("earth.terrarium.cloche.version", String::class.java), "0.2.14+terrarium.0.19.16") }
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
}
