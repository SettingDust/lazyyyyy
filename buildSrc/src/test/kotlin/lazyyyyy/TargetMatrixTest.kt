package lazyyyyy

import cloche.standard.MinecraftRange
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import org.junit.Assert.assertEquals
import org.junit.Test

class TargetMatrixTest {
    @Test fun targetNamesAreUniqueAndPreserveExistingSourceDirectories() {
        assertEquals("21.1", Game.MC211.suffix)
        assertEquals("26.1", Game.MC261.suffix)
        val names = rows.values.map { "${it.loader.name}:${it.game.suffix}" }
        assertEquals(names.size, names.distinct().size)
    }

    @Test fun onlySelectedFabricLineIsMerged() {
        val fabric = games(MinecraftModLoader.fabric)
        assertEquals(listOf(Game.MC201, Game.MC211), fabric.filterNot { it.mergeFabric26 })
        assertEquals(Game.MC201, fabric.first())
    }

    @Test fun compatibilityPreservesHolesAndExactVersions() {
        val selected = listOf(Game.MC264, Game.MC262, Game.MC201, Game.MC261)
        assertEquals(listOf(
            MinecraftRange("1.20.1", "1.20.1"),
            MinecraftRange("26.1", "26.3", endExclusive = true),
            MinecraftRange("26.4", "26.5", endExclusive = true),
        ), selected.compatibilityRanges())
    }
}
