import cloche.standard.*
import earth.terrarium.cloche.api.attributes.TargetAttributes

plugins {
    java
    id("earth.terrarium.cloche")
    id("com.palantir.git-version")
}

if (version == Project.DEFAULT_VERSION) {
    version = gitVersionInput()
}

createMultiversionDependencies()
createStandardPackaging()

// Cloche runs ClassExtensionsProcessor in javac; export its compiler internals
// only to the compiler worker, not to Gradle itself or the game JVM.
tasks.withType<JavaCompile>().configureEach {
    options.isFork = true
    val javacExports = listOf("api", "code", "processing", "tree", "util").map {
        "--add-exports=jdk.compiler/com.sun.tools.javac.$it=ALL-UNNAMED"
    }
    options.forkOptions.jvmArgs = options.forkOptions.jvmArgs.orEmpty() + javacExports
}

repositories {
    mavenCentral()
    maven("https://settingdust-maven.web.app/maven/")
    maven("https://repo.nyon.dev/releases") { content { includeGroup("dev.nyon") } }
    maven("https://repo.spongepowered.org/maven") { content { includeGroup("org.spongepowered") } }
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
    cloche {
        librariesMinecraft()
        main()
        mavenFabric()
        mavenForge()
        mavenNeoforged()
        mavenNeoforgedMeta()
        mavenParchment()
    }
}

dependencies.attributesSchema {
    attribute(TargetAttributes.MOD_LOADER) { compatibilityRules.add(CommonLoaderCompatibility::class) }
    attribute(TargetAttributes.CLOCHE_MOD_LOADER) { compatibilityRules.add(CommonLoaderCompatibility::class) }
}
