package cloche.standard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class VersionVariantsTest {
    private val api = variantsOf("1.21" to "legacy", "26.1" to "base")
    private val providers = variantsOf("1.21" to "map", "26.4" to "registry")
    private val extraction = variantsOf("26.1" to "renderer", "26.2" to "extractor")
    private val adapters = variantsOf("1.21" to "common", "26.1" to "neo", "26.3" to "newNeo")
    private val sources = adapters + api + providers + extraction
    private val versions = listOf("1.21.1", "26.1.2", "26.2", "26.3", "26.4")
    private val selected = versions.associateWith(sources::forVersion)

    @Test fun selectsByNumericChangePoint() {
        val changes = variantsOf("1.21.10" to "new", "1.21.2" to "old")
        assertEquals(emptyList<String>(), changes.forVersion("1.21.1"))
        assertEquals(listOf("old"), changes.forVersion("1.21.9"))
        assertEquals(listOf("new"), changes.forVersion("1.21.10"))
        assertEquals(listOf("new"), changes.forVersion("1.21.11"))
    }

    @Test fun rejectsDuplicateStartsAndPreservesGroupOrder() {
        assertThrows(IllegalArgumentException::class.java) { variantsOf("26.1" to 1, "26.1" to 2) }
        assertEquals(listOf("legacy", "map"), (api + providers + api).forVersion("1.21.1"))
    }

    @Test fun switchesLoaderAndGameApisIndependently() {
        assertEquals(listOf("neo", "base", "map", "extractor"), selected.getValue("26.2"))
        assertEquals(listOf("newNeo", "base", "map", "extractor"), selected.getValue("26.3"))
        val shared = sharedSourcesByVersion(selected, versions.reversed())
        assertEquals(emptyList<String>(), shared.getValue("1.21.1"))
        assertEquals(listOf("map"), shared.getValue("26.1.2"))
        assertEquals(listOf("neo", "base", "map"), shared.getValue("26.2"))
        assertEquals(listOf("base", "map", "extractor"), shared.getValue("26.3"))
        assertEquals(listOf("newNeo", "base", "extractor"), shared.getValue("26.4"))
    }

    @Test fun onlyIncludedMembersCanSupplyClasses() {
        val shared = sharedSourcesByVersion(selected, listOf("26.1.2", "26.3", "26.4"))
        assertEquals(emptyList<String>(), shared.getValue("26.1.2"))
        assertEquals(listOf("base", "map"), shared.getValue("26.3"))
        assertEquals(listOf("newNeo", "base", "extractor"), shared.getValue("26.4"))
    }

    @Test fun rejectsMissingAndDuplicateMembers() {
        assertThrows(NoSuchElementException::class.java) { sharedSourcesByVersion(selected, listOf("27")) }
        assertThrows(IllegalArgumentException::class.java) { sharedSourcesByVersion(selected, versions + "26.2") }
    }
}
