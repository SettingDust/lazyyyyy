// #region Plugin Management

dependencyResolutionManagement {
    pluginManagement {
        repositories {
            mavenCentral()
            gradlePluginPortal()
            maven("https://maven.msrandom.net/repository/cloche")
            maven("https://raw.githubusercontent.com/settingdust/maven/main/repository/") {
                name = "SettingDust's Maven"
            }
            mavenLocal()
        }
    }
}

// #endregion

// #region Multi-Version Dependency DSL

fun interface ArtifactFormatter {
    fun format(artifact: String, loader: String, mcVersion: String): String

    companion object {
        val simple = ArtifactFormatter { artifact, _, _ -> artifact }
        val dashLoader = ArtifactFormatter { artifact, loader, _ -> "$artifact-$loader" }
        val dashLoaderMc = ArtifactFormatter { artifact, loader, mcVersion -> "$artifact-$loader-$mcVersion" }
    }
}

fun interface VersionFormatter {
    fun format(mcVer: String, version: String, loader: String): String

    companion object {
        val simple = VersionFormatter { _, version, _ -> version }
        val dashLoader = VersionFormatter { _, version, loader -> "$version-$loader" }
        val plusLoader = VersionFormatter { _, version, loader -> "$version+$loader" }
        val loaderUnderscore = VersionFormatter { _, version, loader -> "${loader}_$version" }
    }
}

class LoaderVariantBuilder {
    var artifactFormatter: ArtifactFormatter = ArtifactFormatter.simple
    var versionFormatter: VersionFormatter = VersionFormatter.simple

    fun artifact(formatter: ArtifactFormatter) {
        artifactFormatter = formatter
    }

    fun artifact(block: (artifact: String, loader: String, mcVersion: String) -> String) {
        artifactFormatter = ArtifactFormatter(block)
    }

    fun version(formatter: VersionFormatter) {
        versionFormatter = formatter
    }

    fun version(block: (mcVer: String, version: String, loader: String) -> String) {
        versionFormatter = VersionFormatter(block)
    }

    internal fun build() = LoaderVariant(artifactFormatter, versionFormatter)
}

data class LoaderVariant(
    val artifactFormatter: ArtifactFormatter,
    val versionFormatter: VersionFormatter
)

class McVersionBuilder(private val mcVersion: String) {
    private val loaders = mutableMapOf<String, LoaderVariant>()
    var modVersion: String = ""

    fun loader(name: String, block: LoaderVariantBuilder.() -> Unit = {}) {
        loaders[name] = LoaderVariantBuilder().apply(block).build()
    }

    internal fun build() = McVersionConfig(mcVersion, modVersion, loaders)
}

data class McVersionConfig(
    val mcVersion: String,
    val modVersion: String,
    val loaders: Map<String, LoaderVariant>
)

class MultiVersionDepBuilder(val id: String, val group: String) {
    var artifact: String = id
    var versionFormat: (mcVer: String, ver: String) -> String = { _, v -> v }

    private val configs = mutableListOf<McVersionConfig>()

    fun version(mcVersion: String, block: McVersionBuilder.() -> Unit) {
        configs.add(McVersionBuilder(mcVersion).apply(block).build())
    }

    internal fun build() = MultiVersionDep(id, group, artifact, configs, versionFormat)
}

data class MultiVersionDep(
    val id: String,
    val group: String,
    val artifact: String,
    val configs: List<McVersionConfig>,
    val versionFormat: (String, String) -> String
)

fun VersionCatalogBuilder.dependency(id: String, group: String, block: MultiVersionDepBuilder.() -> Unit) {
    val dep = MultiVersionDepBuilder(id, group).apply(block).build()

    val allLoaders = dep.configs.flatMap { it.loaders.keys }.toSet()
    val isSingleLoader = allLoaders.size == 1
    val isSingleMcVersion = dep.configs.size == 1

    dep.configs.forEach { config ->
        val version = dep.versionFormat(config.mcVersion, config.modVersion)
        val mcVersionName = "mc${config.mcVersion.replace(".", "")}"

        config.loaders.forEach { (loaderName, variant) ->
            val finalArtifact = variant.artifactFormatter.format(dep.artifact, loaderName, config.mcVersion)
            val finalVersion = variant.versionFormatter.format(config.mcVersion, version, loaderName)

            val catalogId = when {
                isSingleMcVersion && isSingleLoader -> dep.id
                isSingleMcVersion -> "${dep.id}-$loaderName"
                isSingleLoader -> "${dep.id}-$mcVersionName"
                else -> "${dep.id}-$mcVersionName-$loaderName"
            }

            library(catalogId, dep.group, finalArtifact).version(finalVersion)
        }
    }
}

@Suppress("SpellCheckingInspection")
fun VersionCatalogBuilder.modrinth(id: String, block: MultiVersionDepBuilder.() -> Unit) {
    dependency(id, "maven.modrinth", block)
}

// #endregion

// #region Version Catalog

dependencyResolutionManagement.versionCatalogs.create("catalog") {
    library("mixin-fabric", "net.fabricmc", "sponge-mixin")
        .version("0.17.0+mixin.0.8.7")

    dependency("mixinextras", "io.github.llamalad7") {
        artifact = "mixinextras"

        version("*") {
            modVersion = "0.5.0"
            loader("forge") { artifact(ArtifactFormatter.dashLoader) }
            loader("fabric") { artifact(ArtifactFormatter.dashLoader) }
            loader("common") { artifact(ArtifactFormatter.dashLoader) }
        }
    }

    library("preloadingTricks", "settingdust.preloading_tricks", "PreloadingTricks")
        .version("3.5.9")


    dependency("klf", "dev.nyon") {
        artifact = "KotlinLangForge"
        versionFormat = { _, ver -> "2.11.2-k2.3.20-$ver" }

        version("20") {
            modVersion = "2.0"
            loader("forge") { version(VersionFormatter.plusLoader) }
        }

        version("21") {
            modVersion = "3.1"
            loader("neoforge") { version(VersionFormatter.plusLoader) }
        }
    }

    library("betterLog4jConfig", "maven.modrinth", "better-log4j-config").version("1.2.0-fabric")

    library("hash4j", "com.dynatrace.hash4j", "hash4j").version("0.29.0")

    dependency("fzzy_config", "me.fzzyhmstrs") {
        versionFormat = { mcVersion, version -> "$version+$mcVersion" }

        version("1.20.1") {
            modVersion = "0.7.5"
            loader("forge") { version(VersionFormatter.plusLoader) }
            loader("fabric")
        }

        version("1.21") {
            modVersion = "0.7.5"
            loader("neoforge") { version(VersionFormatter.plusLoader) }
            loader("fabric")
        }
    }

    modrinth("dynamictrees") {
        version("1.20") {
            modVersion = "1.4.10"
            loader("forge") { version { mcVer, version, _ -> "$mcVer.1-$version" } }
        }

        version("1.21") {
            modVersion = "1.7.0"
            loader("neoforge") { version { _, version, _ -> version } }
            loader("fabric") { version { _, version, _ -> "$version-BETA1" } }
        }
    }

    dependency("connector-mc120", "org.sinytra") {
        artifact = "Connector"

        version("1.20") {
            modVersion = "1.0.0-beta.48+1.20.1"
            loader("forge")
        }
    }

    dependency("connector-mc121", "org.sinytra") {
        artifact = "connector"

        version("1.21") {
            modVersion = "2.0.0-beta.14+1.21.1"
            loader("neoforge")
        }
    }

    dependency("forgifiedFabricApi-mc120", "dev.su5ed.sinytra.fabric-api") {
        artifact = "fabric-api"

        version("1.20") {
            modVersion = "0.92.6+1.11.14+1.20.1"
            loader("forge")
        }
    }

    dependency("forgifiedFabricApi-mc121", "org.sinytra.forgified-fabric-api") {
        artifact = "forgified-fabric-api"

        version("1.21") {
            modVersion = "0.116.7+2.2.4+1.21.1"
            loader("neoforge")
        }
    }

    dependency("fzzy_config", "me.fzzyhmstrs") {
        versionFormat = { mcVersion, version -> "$version+$mcVersion" }

        version("1.20") {
            modVersion = "0.7.6"
            loader("forge") {
                version { mcVer, version, loader ->
                    "$version.1+$loader"
                }
            }
            loader("fabric") {
                version { mcVer, version, _ ->
                    "$version.1"
                }
            }
        }

        version("1.21") {
            modVersion = "0.7.6"
            loader("neoforge") { version(VersionFormatter.plusLoader) }
            loader("fabric")
        }

        version("26.1") {
            modVersion = "0.7.6"
            loader("neoforge") { version(VersionFormatter.plusLoader) }
            loader("fabric")
        }
    }
}

// #endregion

// #region Project Settings

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "Lazyyyyy"

// #endregion