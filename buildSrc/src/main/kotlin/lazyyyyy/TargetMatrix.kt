package lazyyyyy

import cloche.standard.MinecraftRange
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import java.lang.module.ModuleDescriptor.Version as ReleaseVersion

enum class Game(
    val mc: String, val lower: String, val upper: String,
    val featureVersion: String,
    val javaRelease: Int = 25, val parchment: String? = null,
) {
    MC201("1.20.1", "1.20.1", "1.20.1", "1.20.1", 17, "2023.09.03"),
    MC211("1.21.1", "1.21", "1.22", "1.21", 21, "2024.11.17"),
    MC261("26.1.2", "26.1", "26.2", "26.1"),
    MC262("26.2", "26.2", "26.3", "26.1"),
    MC263("26.3", "26.3", "26.4", "26.1"),
    MC264("26.4", "26.4", "26.5", "26.1");

    // Source directories and run tasks use the compatibility line, not the patch version.
    val suffix get() = if (mc.startsWith("1.")) mc.removePrefix("1.") else lower
    // Only the tested 26.x line shares a Fabric archive. Mapping availability is unrelated.
    val mergeFabric26 get() = mc.startsWith("26.")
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

// Cloche accepts one interval. Only coalesce adjacent ranges in the published Maven union.
fun List<Game>.compatibilityRanges(): List<MinecraftRange> = buildList {
    for (game in this@compatibilityRanges.sortedBy { ReleaseVersion.parse(it.lower) }) {
        val previous = lastOrNull()
        val adjacent = previous?.end == game.lower && previous.endExclusive && game.lower != game.upper
        val start = if (adjacent) removeLast().start else game.lower
        add(MinecraftRange(start, game.upper, endExclusive = game.lower != game.upper))
    }
}
