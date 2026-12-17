package cloche.standard

import com.google.gson.JsonParser
import org.junit.Assert.*
import org.junit.Test

class MergeFabricMetadataTest {
    private fun mod(version: String, extra: String = "") = JsonParser.parseString(
        """{"id":"test","depends":{"minecraft":$version,"fabricloader":"*"}$extra}"""
    ).asJsonObject

    @Test fun preservesGapsAndDeduplicatesMixins() {
        val a = mod(""""~26.1"""", """, "mixins":["common.json"]""")
        val b = mod("""["~26.3","~26.1"]""", """, "mixins":["common.json",{"config":"client.json","environment":"client"}]""")
        val result = mergeFabricMetadata(mapOf("b" to b, "a" to a))
        assertEquals(JsonParser.parseString("""["~26.1","~26.3"]"""), result.getAsJsonObject("depends")["minecraft"])
        assertEquals(b["mixins"], result["mixins"])
        assertEquals(1, a.getAsJsonArray("mixins").size())
    }

    @Test fun acceptsAbsentMixinsAndRejectsDifferentDependencies() {
        val a = mod(""""~26.1"""")
        val b = mod(""""~26.2"""")
        val inputs = mapOf("a" to a, "b" to b)
        assertFalse(mergeFabricMetadata(inputs).has("mixins"))
        b.getAsJsonObject("depends").addProperty("fabricloader", ">=1")
        val error = assertThrows(IllegalArgumentException::class.java) { mergeFabricMetadata(inputs) }
        assertTrue(error.message!!.contains("depends"))
    }
}
