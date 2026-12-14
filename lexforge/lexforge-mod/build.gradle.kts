plugins {
    alias(catalog.plugins.kotlin.jvm)
    alias(catalog.plugins.kotlin.plugin.serialization)

    alias(catalog.plugins.architectury.plugin)
    alias(catalog.plugins.architectury.loom)

    alias(catalog.plugins.shadow)
}

val id: String by rootProject.properties

architectury {
    forge()
    platformSetupLoomIde()
}

dependencies {
    forge(catalog.lexforge)
    minecraft(catalog.minecraft)
    mappings(loom.officialMojangMappings())
}

loom {
    forge {
        mixinConfig("$id.forge.mixins.json")
    }

    addRemapConfiguration("modForgeRuntimeLibrary") {
        targetConfigurationName = "forgeRuntimeLibrary"
        onCompileClasspath = true
        onRuntimeClasspath = true
    }

    mixin {
        defaultRefmapName = "$id.forge.refmap.json"
    }
}

dependencies {
    catalog.mixinextras.common.let {
        compileOnly(it)
        annotationProcessor(it)
    }

    catalog.mixinextras.lexforge.let {
        include(it)
        implementation(it)
    }

    catalog.mixinsquared.lexforge.let {
        include(it)
        implementation(it)
    }

    catalog.kotlinx.coroutines.debug.let {
//        shadow(it) {
//            isTransitive = false
//        }
        implementation(it)
    }

    include(catalog.reflect)


    include(catalog.caffeine)
    include(catalog.caffeine.coroutines)

    implementation(project(":xplat")) { isTransitive = false }
    include(project(":xplat:xplat-lexforge")) { isTransitive = false }

    modImplementation(catalog.sinytra.connector)
    modImplementation(catalog.forgified.fabric.api) { exclude(module = "fabric-loader") }
    implementation(catalog.kotlin.forge)

    catalog.mixin.constraints.let {
        include(it)
        implementation(it)
    }

    modImplementation(catalog.yacl.forge) {
        exclude(module = "kotlin-stdlib")
        exclude(module = "annotations")
        exclude(module = "gson")
    }

    modImplementation(catalog.kiwi.forge)

    modImplementation(catalog.prism.forge)

    modImplementation("maven.modrinth:moonlight:forge_1.20-2.13.48")
    modImplementation("maven.modrinth:weapon-master:1.4.3-1.20.1")

    modImplementation("maven.modrinth:dynamictrees:1.20.1-1.4.1")

    modImplementation("fuzs.puzzleslib:puzzleslib-forge:8.1.25")

    modImplementation("maven.modrinth:ice-and-fire-dragons:2.1.13-1.20.1-beta-5")
    modRuntimeOnly("maven.modrinth:citadel:2.6.1")

    modImplementation("maven.modrinth:timeless-and-classics-zero:1.1.4-hotfix,1.20.1")

    modImplementation("maven.modrinth:blue-skies:1.3.31")

    modImplementation("curse.maven:packmenu-358191:5503481")

    modImplementation("maven.modrinth:nuclearcraft-neoteric:1.2.0")

    modImplementation("maven.modrinth:cable-tiers:1.20.1-1.2.2")
    modImplementation("maven.modrinth:refined-storage:1.12.4")

    modImplementation("maven.modrinth:chloride:FORGE-mc1.20.1-v1.7.0")

    modImplementation("maven.modrinth:the-impossible-library:0.4.4")
}

tasks {
    shadowJar {
        configurations = listOf(project.configurations.shadow.get())

//        relocate("kotlinx.coroutines.debug", "shadow.kotlinx.coroutines.debug") {
//            exclude("kotlinx.coroutines.debug.internal.*")
//        }

        mergeServiceFiles()
    }

    remapJar {
        inputFile = shadowJar.flatMap { it.archiveFile }
    }
}